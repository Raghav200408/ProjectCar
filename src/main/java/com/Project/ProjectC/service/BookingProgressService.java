package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.BookingAssignment;
import com.Project.ProjectC.entity.BookingInspection;
import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.repository.BookingInspectionRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.BookingPartRepository;
import com.Project.ProjectC.entity.BookingPart;
import com.Project.ProjectC.security.service.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingProgressService {
    private final BookingRepository bookings;
    private final BookingAssignmentRepository assignments;
    private final BookingInspectionRepository inspections;
    private final BookingPartRepository parts;
    private final BookingPartService bookingPartService;

    public record AssignmentProgress(String technician, String status, OffsetDateTime updatedAt) {}
    public record ChecklistProgress(Long id, String checklist, String item, String type,
                                    String result, String notes, String technician,
                                    OffsetDateTime updatedAt) {}
    public record PartProgress(Long id, String name, Integer quantity, BigDecimal unitPrice,
                               String customerApproval, String orderStatus,
                               String workStatus, OffsetDateTime updatedAt) {
        public PartProgress(BookingPart part) {
            this(part.getId(), part.getName(), part.getQuantity(), part.getUnitPrice(),
                    part.getCustomerApproval() == null ? "approved" : part.getCustomerApproval(), part.getStatus(),
                    part.getWorkStatus(), part.getUpdatedAt());
        }
    }
    public record ProgressSnapshot(Long bookingId, String bookingReference, String status,
                                   OffsetDateTime updatedAt, List<AssignmentProgress> assignments,
                                   List<ChecklistProgress> checklists, List<PartProgress> parts) {}

    @Transactional
    public ProgressSnapshot getProgress(Long bookingId, CustomUserDetails principal) {
        Booking booking = bookings.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
        boolean manager = principal != null && principal.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_MANAGER".equals(authority.getAuthority()));
        if (!manager && (principal == null || !booking.getCustomer().getId().equals(principal.getUserId()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied.");
        }
        bookingPartService.reconcileArrivalStatus(booking);
        List<AssignmentProgress> assignmentRows = assignments.findByBooking_IdOrderByAssignedAtDesc(bookingId).stream()
                .map(a -> new AssignmentProgress(technicianName(a), a.getStatus(), a.getUpdatedAt()))
                .toList();
        List<ChecklistProgress> checklistRows = inspections.findByBooking_IdOrderByUpdatedAtDesc(bookingId).stream()
                .map(i -> new ChecklistProgress(i.getId(), i.getChecklist().getName(), itemName(i),
                        i.getChecklist().getInspections() == null ? "inspection"
                                : i.getChecklist().getInspections().getType().name(),
                        i.getResult(), i.getTechnicianNotes(),
                        i.getTechnicianProfile().getUser().getFirstName() + " "
                                + (i.getTechnicianProfile().getUser().getLastName() == null ? ""
                                : i.getTechnicianProfile().getUser().getLastName()), i.getUpdatedAt()))
                .sorted(Comparator.comparing(ChecklistProgress::updatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        return new ProgressSnapshot(booking.getId(), booking.getBookingReference(), booking.getStatus(),
                booking.getUpdatedAt(), assignmentRows, checklistRows,
                parts.findByBooking_IdOrderByCreatedAtAsc(bookingId).stream()
                        .map(PartProgress::new).toList());
    }

    private String technicianName(BookingAssignment assignment) {
        var user = assignment.getTechnicianProfile().getUser();
        return user.getFirstName() + (user.getLastName() == null ? "" : " " + user.getLastName());
    }

    private String itemName(BookingInspection inspection) {
        if (inspection.getChecklistItem() != null) return inspection.getChecklistItem().getCheckName();
        String notes = inspection.getTechnicianNotes();
        if (notes != null && notes.startsWith("Checklist completion review:")) return "Checklist review";
        return "Checklist update";
    }
}
