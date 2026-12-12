package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.BookingPart;
import com.Project.ProjectC.entity.InspectionChecklistItem;
import com.Project.ProjectC.model.BookingPartItemRequestDTO;
import com.Project.ProjectC.model.BookingPartResponseDTO;
import com.Project.ProjectC.model.BookingPartWorkStatusRequestDTO;
import com.Project.ProjectC.model.BookingPartOptionDTO;
import com.Project.ProjectC.model.BookingPartsRequestDTO;
import com.Project.ProjectC.repository.BookingPartRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.security.service.CustomUserDetails;
import com.Project.ProjectC.repository.InspectionChecklistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingPartService {
    private final BookingPartRepository bookingParts;
    private final BookingRepository bookings;
    private final InspectionChecklistItemRepository checklistItems;
    private final BookingAssignmentRepository assignments;
    private final NotificationService notifications;

    @Transactional(readOnly = true)
    public List<BookingPartOptionDTO> listOptions() {
        return checklistItems.findAllActiveForParts().stream()
                .map(BookingPartOptionDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingPartResponseDTO> listBookingParts(Long bookingId, CustomUserDetails principal) {
        if (!bookings.existsById(bookingId)) {
            throw notFound("Booking not found.");
        }
        boolean manager = principal != null && principal.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_MANAGER".equals(authority.getAuthority()));
        boolean assignedTechnician = principal != null && assignments
                .findByBooking_IdOrderByAssignedAtDesc(bookingId).stream()
                .anyMatch(assignment -> assignment.getTechnicianProfile().getUser().getId()
                        .equals(principal.getUserId()));
        if (!manager && !assignedTechnician) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied.");
        }
        return bookingParts.findByBooking_IdOrderByCreatedAtAsc(bookingId).stream()
                .map(BookingPartResponseDTO::new)
                .toList();
    }

    @Transactional
    public List<BookingPartResponseDTO> addParts(BookingPartsRequestDTO request) {
        Booking booking = bookings.findDetailedById(request.bookingId())
                .orElseThrow(() -> notFound("Booking not found."));

        List<BookingPart> parts = request.parts().stream()
                .map(item -> toBookingPart(booking, item))
                .toList();
        return bookingParts.saveAllAndFlush(parts).stream()
                .map(BookingPartResponseDTO::new)
                .toList();
    }

    @Transactional
    public BookingPartResponseDTO updateStatus(Long id, String status) {
        BookingPart part = bookingParts.findById(id)
                .orElseThrow(() -> notFound("Booking part not found."));
        Booking booking = bookings.findForUpdate(part.getBooking().getId())
                .orElseThrow(() -> notFound("Booking not found."));
        part.setStatus(status);
        BookingPartResponseDTO response = new BookingPartResponseDTO(bookingParts.saveAndFlush(part));
        reconcileArrivalStatus(booking);
        return response;
    }

    @Transactional
    public void reconcileArrivalStatus(Booking booking) {
        if ("waiting_for_parts".equals(booking.getStatus())
                || "all_parts_arrived".equals(booking.getStatus())) {
            List<BookingPart> linked = bookingParts.findByBooking_IdOrderByCreatedAtAsc(booking.getId());
            List<BookingPart> active = linked.stream()
                    .filter(item -> !"cancelled".equals(item.getStatus())).toList();
            boolean allArrived = !active.isEmpty() && active.stream()
                    .allMatch(item -> "arrived".equals(item.getStatus())
                            || "installed".equals(item.getStatus()));
            String nextStatus = allArrived ? "all_parts_arrived" : "waiting_for_parts";
            if (!nextStatus.equals(booking.getStatus())) {
                booking.setStatus(nextStatus);
                bookings.saveAndFlush(booking);
                if (allArrived) notifications.notifyManagers(booking, "all_parts_arrived", "All parts arrived", "All parts for booking " + booking.getBookingReference() + " have arrived.");
            }
        }
    }

    @Transactional
    public BookingPartResponseDTO updateWorkStatus(Long id, BookingPartWorkStatusRequestDTO request, CustomUserDetails principal) {
        BookingPart part = bookingParts.findById(id)
                .orElseThrow(() -> notFound("Booking part not found."));
        boolean assigned = principal != null && assignments
                .findByBooking_IdOrderByAssignedAtDesc(part.getBooking().getId()).stream()
                .anyMatch(assignment -> assignment.getTechnicianProfile().getUser().getId()
                        .equals(principal.getUserId())
                        && "in_progress".equals(assignment.getStatus()));
        if (!assigned) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Start this assigned job before updating parts.");
        }
        part.setWorkStatus(request.status());
        if (request.technicianNotes() != null) part.setTechnicianNotes(request.technicianNotes().trim());
        if (request.imageBase64() != null) part.setImageBase64(
                request.imageBase64().isBlank() ? null : request.imageBase64());
        return new BookingPartResponseDTO(bookingParts.saveAndFlush(part));
    }

    private BookingPart toBookingPart(Booking booking, BookingPartItemRequestDTO request) {
        InspectionChecklistItem checklistItem = checklistItems.findDetailedById(request.checklistItemId())
                .orElseThrow(() -> notFound("Inspection checklist item not found."));
        if (!"active".equals(checklistItem.getStatus())
                || !"active".equals(checklistItem.getChecklist().getStatus())) {
            throw badRequest("Selected checklist item must be active.");
        }

        BookingPart part = new BookingPart();
        part.setBooking(booking);
        part.setName(checklistItem.getCheckName());
        part.setQuantity(request.quantity());
        part.setUnitPrice(request.unitPrice());
        part.setStatus("requested");
        return part;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
