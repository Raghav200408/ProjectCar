package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.BookingAssignmentRequestDTO;
import com.Project.ProjectC.model.BookingAssignmentResponseDTO;
import com.Project.ProjectC.model.BookingAssignmentsResponse;
import com.Project.ProjectC.model.BookingAssignmentsResponseWithServiceDTO;
import com.Project.ProjectC.model.BookingAssignmentsWithCatalogueResponseDTO;
import com.Project.ProjectC.model.JobHistoryResponseDTO;
import com.Project.ProjectC.model.ServiceLocationDTO;
import com.Project.ProjectC.repository.*;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BookingAssignmentService {
    // Assignments where a technician still holds the job.
    private static final List<String> ACTIVE_STATUSES =
            List.of("assigned", "accepted", "in_progress", "paused");
    private static final List<String> ENDED_STATUSES =
            List.of("cancelled", "rejected", "completed");

    private final BookingAssignmentRepository assignments;
    private final BookingRepository bookings;
    private final TechnicianProfileRepository technicians;
    private final ManagerProfileRepository managers;
    private final NotificationService notifications;

    @Transactional
    public BookingAssignmentResponseDTO createAssignment(
            BookingAssignmentRequestDTO request, Long actorUserId, String actorName) {
        Booking booking =
                bookings.findForUpdate(request.getBookingId())
                        .orElseThrow(() -> notFound("Booking not found."));
        if (isTerminal(booking.getStatus())) {
            throw badRequest("A completed, cancelled, or rejected booking cannot be assigned.");
        }
        ManagerProfile manager = manager(request.getAssignedByManagerId());
        if (!manager.getUser().getId().equals(actorUserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You can only assign bookings as your manager account.");
        }
        TechnicianProfile technician;
        if (Boolean.TRUE.equals(request.getAssignToSelf())) {
            technician =
                    technicians
                            .findByUser_Id(actorUserId)
                            .orElseGet(
                                    () -> {
                                        TechnicianProfile profile = new TechnicianProfile();
                                        profile.setUser(manager.getUser());
                                        profile.setEmployeeCode("MGR-" + actorUserId);
                                        profile.setSpecialization("Manager");
                                        profile.setAvailabilityStatus("available");
                                        return technicians.saveAndFlush(profile);
                                    });
        } else {
            technician = technician(request.getTechnicianProfileId());
        }
        List<BookingAssignment> existing = assignments.findAllForUpdateByBookingId(booking.getId());
        // One row per booking and technician (unique key): reuse it if that technician was removed
        // before.
        BookingAssignment previous =
                existing.stream()
                        .filter(
                                item ->
                                        item.getTechnicianProfile()
                                                .getId()
                                                .equals(technician.getId()))
                        .findFirst()
                        .orElse(null);
        if (previous != null && !ENDED_STATUSES.contains(previous.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Technician is already assigned to this booking.");
        }

        if (Boolean.TRUE.equals(request.getReplaceExisting())) {
            List<BookingAssignment> current =
                    existing.stream()
                            .filter(
                                    item ->
                                            item != previous
                                                    && ACTIVE_STATUSES.contains(item.getStatus()))
                            .toList();
            if (current.isEmpty()) {
                throw badRequest("This booking has no current technician to replace.");
            }
            current.forEach(
                    item -> {
                        item.setStatus("cancelled");
                        item.setCompletedAt(null);
                    });
            assignments.saveAll(current);
            // Work stops until the new technician starts the job.
            if ("in_progress".equals(booking.getStatus()) || "paused".equals(booking.getStatus())) {
                booking.setStatus("assigned");
            }
            // The new technician's Start Job sets the times again.
            booking.setStartedAt(null);
            booking.setCompletedAt(null);
        }

        BookingAssignment assignment = previous == null ? new BookingAssignment() : previous;
        if (previous != null) {
            assignment.setAssignedAt(OffsetDateTime.now());
            assignment.setStartedAt(null);
            assignment.setCompletedAt(null);
        }
        assignment.setBooking(booking);
        assignment.setTechnicianProfile(technician);
        assignment.setAssignedByManager(manager);
        applyUpdates(assignment, request);
        syncBookingStatus(booking, assignment);
        BookingAssignmentResponseDTO response =
                new BookingAssignmentResponseDTO(assignments.saveAndFlush(assignment));
        notifications.notifyUser(
                technician.getUser(),
                booking,
                "job_assigned",
                "Job assigned",
                "Booking " + booking.getBookingReference() + " has been assigned to you.");
        return response;
    }

    @Transactional(readOnly = true)
    public Page<BookingAssignmentResponseDTO> listAssignments(
            Long bookingId,
            Long technicianProfileId,
            Long managerProfileId,
            String status,
            int page,
            int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return assignments
                .search(bookingId, technicianProfileId, managerProfileId, status, pageable)
                .map(BookingAssignmentResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public Page<JobHistoryResponseDTO> getJobHistory(
            Long technicianProfileId,
            LocalDate fromDate,
            LocalDate toDate,
            String status,
            int page,
            int size) {
        if (technicianProfileId == null) {
            throw badRequest("Technician profile ID is required.");
        }
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw badRequest("fromDate must be on or before toDate.");
        }
        String normalizedStatus =
                status == null ? null : status.trim().toLowerCase().replace(' ', '_');
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Specification<BookingAssignment> filters =
                (root, query, criteria) -> {
                    List<Predicate> predicates = new ArrayList<>();
                    predicates.add(
                            criteria.equal(
                                    root.get("technicianProfile").get("id"), technicianProfileId));
                    var assignedAt = root.<OffsetDateTime>get("assignedAt");
                    var assignedDate = criteria.function("date", LocalDate.class, assignedAt);
                    if (fromDate != null) {
                        predicates.add(criteria.greaterThanOrEqualTo(assignedDate, fromDate));
                    }
                    if (toDate != null) {
                        predicates.add(criteria.lessThanOrEqualTo(assignedDate, toDate));
                    }
                    if (normalizedStatus != null) {
                        predicates.add(criteria.equal(root.get("status"), normalizedStatus));
                    }
                    return criteria.and(predicates.toArray(Predicate[]::new));
                };
        return assignments.findAll(filters, pageable).map(JobHistoryResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public BookingAssignmentResponseDTO getAssignment(Long id) {
        return new BookingAssignmentResponseDTO(
                assignments
                        .findDetailedById(id)
                        .orElseThrow(() -> notFound("Booking assignment not found.")));
    }

    @Transactional(readOnly = true)
    public List<BookingAssignmentsResponse> getAssignments(Long id, boolean includeAllDates) {
        List<BookingAssignment> ids =
                assignments
                        .findByTechnicianProfile_Id(id)
                        .orElseThrow(() -> notFound("Booking assignments not found."));
        LocalDate today = LocalDate.now();
        List<BookingAssignmentsResponse> res = new ArrayList<>();
        for (BookingAssignment assignment : ids) {
            Booking booking = assignment.getBooking();
            if (!includeAllDates && !today.equals(booking.getPreferredDate())) {
                continue;
            }
            // Do not show the technician jobs that were taken away (reassign) or cancelled.
            if (ENDED_STATUSES.contains(assignment.getStatus())
                    || ENDED_STATUSES.contains(booking.getStatus())) {
                continue;
            }

            String vehicle = booking.getVehicle().getMake() + " " + booking.getVehicle().getModel();
            String time = booking.getPreferredTime();
            String registrationNumber = booking.getVehicle().getRegistrationNumber();
            if (booking.getServiceItem() != null) {
                res.add(
                        new BookingAssignmentsResponseWithServiceDTO(
                                assignment.getId(),
                                booking.getId(),
                                booking.getBookingReference(),
                                assignment.getTechnicianProfile().getId(),
                                assignment.getAssignedByManager().getId(),
                                vehicle,
                                booking.getPreferredDate(),
                                time,
                                registrationNumber,
                                booking.getServiceItem().getName(),
                                String.valueOf(booking.getServiceItem().getId()),
                                assignment.getStatus(),
                                booking.getStatus(),
                                assignment.getNotes(),
                                booking.getCustomerNotes(),
                                booking.getManagerNotes(),
                                null,
                                ServiceLocationDTO.of(booking)));
            } else if (booking.getServiceCatalog() != null) {
                res.add(
                        new BookingAssignmentsWithCatalogueResponseDTO(
                                assignment.getId(),
                                booking.getId(),
                                booking.getBookingReference(),
                                assignment.getTechnicianProfile().getId(),
                                assignment.getAssignedByManager().getId(),
                                vehicle,
                                booking.getPreferredDate(),
                                time,
                                registrationNumber,
                                booking.getServiceCatalog().getName(),
                                String.valueOf(booking.getServiceCatalog().getId()),
                                assignment.getStatus(),
                                booking.getStatus(),
                                assignment.getNotes(),
                                booking.getCustomerNotes(),
                                booking.getManagerNotes(),
                                null,
                                ServiceLocationDTO.of(booking)));
            }
        }
        return res;
    }

    @Transactional
    public BookingAssignmentResponseDTO updateAssignment(
            Long id, BookingAssignmentRequestDTO request) {
        BookingAssignment assignment =
                assignments
                        .findForUpdate(id)
                        .orElseThrow(() -> notFound("Booking assignment not found."));
        if ("in_progress".equals(request.getStatus())
                && assignments
                        .findByTechnicianProfile_Id(assignment.getTechnicianProfile().getId())
                        .orElse(List.of())
                        .stream()
                        .anyMatch(
                                other ->
                                        !other.getId().equals(id)
                                                && "in_progress".equals(other.getStatus()))) {
            throw badRequest("Pause or complete your current job before starting another.");
        }
        validateImmutableFields(assignment, request);
        if ("ready_for_pickup".equals(assignment.getBooking().getStatus())) {
            throw badRequest("A booking ready for pickup cannot be changed by the technician.");
        }
        if ("paused".equals(request.getStatus())) {
            String reason = clean(request.getPauseReason());
            if (reason == null) throw badRequest("A reason is required to pause the job.");
            assignment.getBooking().setPauseReason(reason);
        }
        String previousStatus = assignment.getStatus();
        applyUpdates(assignment, request);
        syncBookingStatus(assignment.getBooking(), assignment);
        recordWorkTimes(assignment.getBooking(), previousStatus, assignment.getStatus());
        BookingAssignmentResponseDTO response =
                new BookingAssignmentResponseDTO(assignments.saveAndFlush(assignment));
        if (!assignment.getStatus().equals(previousStatus)) {
            Booking booking = assignment.getBooking();
            if ("paused".equals(assignment.getStatus()))
                notifications.notifyManagers(
                        booking,
                        "job_paused",
                        "Job paused",
                        "Booking "
                                + booking.getBookingReference()
                                + " paused: "
                                + booking.getPauseReason());
            else if ("completed".equals(assignment.getStatus())) {
                notifications.notifyManagers(
                        booking,
                        "job_completed",
                        "Job ready for review",
                        "Review the completed work for booking "
                                + booking.getBookingReference()
                                + ".");
                notifications.notifyUser(
                        booking.getCustomer(),
                        booking,
                        "service_completed",
                        "Service completed",
                        "The service work for your booking "
                                + booking.getBookingReference()
                                + " is complete. We will let you know when your vehicle is ready for pickup.");
            }
        }
        return response;
    }

    private void validateImmutableFields(
            BookingAssignment assignment, BookingAssignmentRequestDTO request) {
        if (!assignment.getBooking().getId().equals(request.getBookingId())) {
            throw badRequest("Assignment booking cannot be changed through this API.");
        }
        if (!assignment.getTechnicianProfile().getId().equals(request.getTechnicianProfileId())) {
            throw badRequest("Assigned technician cannot be changed through this API.");
        }
        if (!assignment.getAssignedByManager().getId().equals(request.getAssignedByManagerId())) {
            throw badRequest("Assigning manager cannot be changed through this API.");
        }
    }

    private void applyUpdates(BookingAssignment assignment, BookingAssignmentRequestDTO request) {
        String status = request.getStatus() == null ? assignment.getStatus() : request.getStatus();
        assignment.setStatus(status);
        assignment.setNotes(clean(request.getNotes()));

        if ("in_progress".equals(status) || "completed".equals(status)) {
            if (request.getStartedAt() != null) assignment.setStartedAt(request.getStartedAt());
            if (assignment.getStartedAt() == null) assignment.setStartedAt(OffsetDateTime.now());
        } else if (request.getStartedAt() != null) {
            throw badRequest(
                    "Started time is valid only for in-progress or completed assignments.");
        }

        if ("completed".equals(status)) {
            if (request.getCompletedAt() != null)
                assignment.setCompletedAt(request.getCompletedAt());
            if (assignment.getCompletedAt() == null)
                assignment.setCompletedAt(OffsetDateTime.now());
        } else if (request.getCompletedAt() != null) {
            throw badRequest("Completed time is valid only for completed assignments.");
        } else {
            assignment.setCompletedAt(null);
        }

        if (assignment.getCompletedAt() != null
                && assignment.getStartedAt() != null
                && assignment.getCompletedAt().isBefore(assignment.getStartedAt())) {
            throw badRequest("Completed time cannot be earlier than started time.");
        }
    }

    private TechnicianProfile technician(Long id) {
        TechnicianProfile technician =
                technicians.findById(id).orElseThrow(() -> notFound("Technician not found."));
        if (technician.getUser().getDeletedAt() != null
                || !"active".equals(technician.getUser().getStatus())) {
            throw badRequest("Technician account must be active.");
        }
        if (!"available".equals(technician.getAvailabilityStatus())) {
            throw badRequest("Technician must be available for assignment.");
        }
        return technician;
    }

    private ManagerProfile manager(Long id) {
        ManagerProfile manager =
                managers.findById(id).orElseThrow(() -> notFound("Manager not found."));
        if (manager.getUser().getDeletedAt() != null
                || !"active".equals(manager.getUser().getStatus())) {
            throw badRequest("Manager account must be active.");
        }
        return manager;
    }

    private void syncBookingStatus(Booking booking, BookingAssignment assignment) {
        String assignmentStatus = assignment.getStatus();
        if ("completed".equals(assignmentStatus)) {
            boolean othersActive =
                    assignments.findAllForUpdateByBookingId(booking.getId()).stream()
                            .anyMatch(
                                    item ->
                                            !item.getId().equals(assignment.getId())
                                                    && ACTIVE_STATUSES.contains(item.getStatus()));
            if (!othersActive) {
                booking.setStatus("completed");
                if (booking.getCompletedAt() == null) booking.setCompletedAt(OffsetDateTime.now());
                booking.setCancelledAt(null);
            }
        } else if ("in_progress".equals(assignmentStatus)) {
            booking.setStatus("in_progress");
            booking.setCompletedAt(null);
            booking.setPauseReason(null);
        } else if ("paused".equals(assignmentStatus)) {
            booking.setStatus("paused");
            booking.setCompletedAt(null);
        } else if (("assigned".equals(assignmentStatus) || "accepted".equals(assignmentStatus))
                && ("requested".equals(booking.getStatus())
                        || "confirmed".equals(booking.getStatus())
                        || "all_parts_arrived".equals(booking.getStatus()))) {
            booking.setStatus("assigned");
        }
    }

    // Start Job stores bookings.started_at once (Pause / Resume do not change it).
    // Complete Job stores bookings.completed_at; Reopen (completed -> in_progress) clears it.
    private void recordWorkTimes(Booking booking, String previousStatus, String newStatus) {
        if (previousStatus.equals(newStatus)) return;
        if ("in_progress".equals(newStatus)) {
            if (booking.getStartedAt() == null) booking.setStartedAt(OffsetDateTime.now());
            if ("completed".equals(previousStatus)) booking.setCompletedAt(null);
        } else if ("completed".equals(newStatus)) {
            booking.setCompletedAt(OffsetDateTime.now());
        }
    }

    private boolean isTerminal(String status) {
        return "completed".equals(status)
                || "ready_for_pickup".equals(status)
                || "cancelled".equals(status)
                || "rejected".equals(status);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
