package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.BookingAssignment;
import com.Project.ProjectC.entity.WorkshopJob;
import com.Project.ProjectC.entity.WorkshopJobEvent;
import com.Project.ProjectC.model.BookingResponseDTO;
import com.Project.ProjectC.model.QualityReviewRequestDTO;
import com.Project.ProjectC.model.CreateWorkshopJobRequestDTO;
import com.Project.ProjectC.model.WorkshopJobResponseDTO;
import com.Project.ProjectC.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorkshopJobService {
    public static final List<String> STAGES = List.of("assigned", "checked_in", "inspection", "repair_in_progress", "quality_check", "ready_for_pickup");
    private final WorkshopJobRepository jobs;
    private final BookingAssignmentRepository assignments;
    private final BookingRepository bookings;
    private final WorkshopJobEventRepository events;
    private final TechnicianProfileRepository technicians;
    private final ManagerProfileRepository managers;

    @Transactional
    public Details reviewQuality(Long id, QualityReviewRequestDTO request, Long actorId, String actorName) {
        var found = jobs.findDetailedById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workshop job not found."));
        var booking = bookings.findForUpdate(found.getBooking().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
        var job = jobs.findForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workshop job not found."));
        if (!Objects.equals(job.getVersion(), request.getVersion())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This job has changed. Refresh its details before reviewing.");
        }
        if (!"active".equals(job.getStatus()) || !"quality_check".equals(job.getStage())
                || List.of("completed", "cancelled", "rejected").contains(booking.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only active jobs in Quality Check can be reviewed.");
        }
        if (!List.of("approve", "rework").contains(request.getDecision())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid review decision.");
        }
        String reason = request.getReason() == null ? "" : request.getReason().trim();
        if ("rework".equals(request.getDecision()) && reason.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A reason is required when returning work for repair.");
        }
        String nextStage = "approve".equals(request.getDecision()) ? "ready_for_pickup" : "repair_in_progress";
        var event = new WorkshopJobEvent(); event.setJob(job);
        event.setType("approve".equals(request.getDecision()) ? "quality_approved" : "returned_for_rework");
        event.setPreviousStage(job.getStage()); event.setNewStage(nextStage);
        event.setActorUserId(actorId); event.setActorName(actorName); event.setNotes(reason.isEmpty() ? null : reason);
        job.setStage(nextStage); job.setStageEnteredAt(java.time.OffsetDateTime.now());
        jobs.saveAndFlush(job); events.save(event);
        return details(id);
    }

    public record Details(WorkshopJobResponseDTO job, BookingResponseDTO booking, String arrivalNotes,
            String customerPhone, String customerEmail) {}
    public record Event(Long id, String type, String previousStage, String newStage, Long actorUserId,
            String actorName, String notes, java.time.OffsetDateTime occurredAt) {}

    public Details details(Long id) {
        var job = jobs.findDetailedById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workshop job not found."));
        var assigned = assignments.findByBooking_IdInAndStatusIn(List.of(job.getBooking().getId()),
                List.of("assigned", "accepted", "in_progress", "completed"));
        return new Details(new WorkshopJobResponseDTO(job, assigned), new BookingResponseDTO(job.getBooking()),
                job.getNotes(), job.getBooking().getCustomer().getPhone(), job.getBooking().getCustomer().getEmail());
    }
    public Page<Event> events(Long id, int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination.");
        if (!jobs.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Workshop job not found.");
        return events.findByJob_Id(id, PageRequest.of(page, size,
                Sort.by("occurredAt").descending().and(Sort.by("id").descending())))
                .map(event -> new Event(event.getId(), event.getType(), event.getPreviousStage(), event.getNewStage(),
                        event.getActorUserId(), event.getActorName(), event.getNotes(), event.getOccurredAt()));
    }

    public record EligibleBooking(Long id, String reference, String customerName, String vehicleName,
            String registrationNumber, String serviceName, String status) {}

    public Page<EligibleBooking> eligibleBookings(String search, int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination.");
        return bookings.findEligibleWorkshopBookings("%" + search.trim().toLowerCase(Locale.ROOT) + "%",
                PageRequest.of(page, size, Sort.by("id").descending())).map(booking -> new EligibleBooking(
                booking.getId(), booking.getBookingReference(),
                (booking.getCustomer().getFirstName() + " " + Objects.toString(booking.getCustomer().getLastName(), "")).trim(),
                booking.getVehicle().getMake() + " " + booking.getVehicle().getModel(),
                booking.getVehicle().getRegistrationNumber(),
                booking.getServiceCatalog() != null ? booking.getServiceCatalog().getName() : booking.getServiceItem().getName(),
                booking.getStatus()));
    }

    @Transactional
    public WorkshopJobResponseDTO create(CreateWorkshopJobRequestDTO request, Long actorId, String actorName) {
        var booking = bookings.findForUpdate(request.getBookingId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
        if (!List.of("confirmed", "assigned").contains(booking.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only confirmed or assigned bookings can receive a workshop job.");
        }
        if (jobs.existsByBooking_Id(booking.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This booking already has a workshop job.");
        }
        if (booking.getCustomer().getDeletedAt() != null || !"active".equals(booking.getCustomer().getStatus())
                || booking.getVehicle().getDeletedAt() != null || !"active".equals(booking.getVehicle().getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer and vehicle must be active.");
        }
        var technician = technicians.findById(request.getTechnicianProfileId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Technician not found."));
        if (technician.getUser().getDeletedAt() != null || !"active".equals(technician.getUser().getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Technician account must be active.");
        }
        if (!"available".equals(technician.getAvailabilityStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Technician must be available for assignment.");
        }
        var manager = managers.findByUser_Id(actorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Manager profile not found."));
        if (manager.getUser().getDeletedAt() != null || !"active".equals(manager.getUser().getStatus())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Manager account must be active.");
        }
        if (request.getPromisedAt() != null && !request.getPromisedAt().isAfter(java.time.OffsetDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Promised completion must be in the future.");
        }
        var job = new WorkshopJob();
        job.setReference("JOB-" + UUID.randomUUID());
        job.setBooking(booking);
        job.setTechnicianProfile(technician);
        job.setStage("assigned");
        job.setPromisedAt(request.getPromisedAt());
        job.setNotes(request.getNotes() == null || request.getNotes().isBlank() ? null : request.getNotes().trim());
        job = jobs.saveAndFlush(job);

        var existingAssignment = assignments.findByBooking_IdInAndStatusIn(List.of(booking.getId()),
                List.of("assigned", "accepted", "in_progress", "completed")).stream()
                .filter(assignment -> assignment.getTechnicianProfile().getId().equals(technician.getId()))
                .findFirst();
        if (existingAssignment.isEmpty()) {
            if (assignments.existsByBooking_IdAndTechnicianProfile_Id(booking.getId(), technician.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "This technician has a previous assignment for this booking. Choose another technician.");
            }
            var assignment = new BookingAssignment();
            assignment.setBooking(booking);
            assignment.setTechnicianProfile(technician);
            assignment.setAssignedByManager(manager);
            assignment.setStatus("assigned");
            assignment.setNotes(job.getNotes());
            assignments.saveAndFlush(assignment);
            if ("confirmed".equals(booking.getStatus())) booking.setStatus("assigned");
        }
        var event = new WorkshopJobEvent();
        event.setJob(job); event.setType("created"); event.setNewStage(job.getStage());
        event.setActorUserId(actorId); event.setActorName(actorName); event.setNotes(job.getNotes());
        events.save(event);
        return new WorkshopJobResponseDTO(job, assignments.findByBooking_IdInAndStatusIn(List.of(booking.getId()),
                List.of("assigned", "accepted", "in_progress", "completed")));
    }

    public record Column(String stage, Page<WorkshopJobResponseDTO> jobs) {}
    public List<Column> board(int size) {
        return STAGES.stream().map(stage -> new Column(stage, list(stage, 0, size))).toList();
    }
    public Page<WorkshopJobResponseDTO> list(String stage, int page, int size) {
        if (!STAGES.contains(stage)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid workshop stage.");
        if (page < 0 || size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination.");
        var result = jobs.findByStageAndStatus(stage, "active",
                PageRequest.of(page, size, Sort.by("checkedInAt").ascending().and(Sort.by("id").ascending())));
        if (result.isEmpty()) return result.map(job -> new WorkshopJobResponseDTO(job, List.of()));
        var bookingIds = result.getContent().stream().map(job -> job.getBooking().getId()).toList();
        Map<Long, List<BookingAssignment>> grouped = assignments.findByBooking_IdInAndStatusIn(
                bookingIds, List.of("assigned", "accepted", "in_progress", "completed")).stream()
                .collect(Collectors.groupingBy(assignment -> assignment.getBooking().getId()));
        return result.map(job -> new WorkshopJobResponseDTO(job, grouped.getOrDefault(job.getBooking().getId(), List.of())));
    }
}
