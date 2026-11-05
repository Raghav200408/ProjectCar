package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.BookingAssignmentRequestDTO;
import com.Project.ProjectC.model.BookingAssignmentResponseDTO;
import com.Project.ProjectC.model.BookingAssignmentsResponseDTO;
import com.Project.ProjectC.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingAssignmentService {
    private final BookingAssignmentRepository assignments;
    private final BookingRepository bookings;
    private final TechnicianProfileRepository technicians;
    private final ManagerProfileRepository managers;
    private final WorkshopJobRepository workshopJobs;
    private final WorkshopJobEventRepository workshopJobEvents;

    @Transactional
    public BookingAssignmentResponseDTO createAssignment(BookingAssignmentRequestDTO request, Long actorUserId, String actorName) {
        Booking booking =
                bookings.findForUpdate(request.getBookingId())
                        .orElseThrow(() -> notFound("Booking not found."));
        if (isTerminal(booking.getStatus())) {
            throw badRequest("A completed, cancelled, or rejected booking cannot be assigned.");
        }
        TechnicianProfile technician = technician(request.getTechnicianProfileId());
        ManagerProfile manager = manager(request.getAssignedByManagerId());
        if (!manager.getUser().getId().equals(actorUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only assign bookings as your manager account.");
        }
        if (assignments.existsByBooking_IdAndTechnicianProfile_Id(
                booking.getId(), technician.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Technician is already assigned to this booking.");
        }

        BookingAssignment assignment = new BookingAssignment();
        assignment.setBooking(booking);
        assignment.setTechnicianProfile(technician);
        assignment.setAssignedByManager(manager);
        applyUpdates(assignment, request);
        syncBookingStatus(booking, assignment.getStatus());
        BookingAssignmentResponseDTO response = new BookingAssignmentResponseDTO(assignments.saveAndFlush(assignment));
        if ("assigned".equals(assignment.getStatus())) {
            syncWorkshopJob(booking, technician, actorUserId, actorName, assignment.getNotes());
        }
        return response;
    }

    private void syncWorkshopJob(Booking booking, TechnicianProfile technician, Long actorUserId,
            String actorName, String notes) {
        WorkshopJob job = workshopJobs.findByBooking_Id(booking.getId()).orElse(null);
        boolean created = job == null;
        if (created) {
            job = new WorkshopJob();
            job.setReference("JOB-" + java.util.UUID.randomUUID());
            job.setBooking(booking);
            job.setStage("assigned");
        }
        job.setTechnicianProfile(technician);
        job = workshopJobs.saveAndFlush(job);

        WorkshopJobEvent event = new WorkshopJobEvent();
        event.setJob(job);
        event.setType(created ? "created" : "technician_assigned");
        event.setNewStage(job.getStage());
        event.setActorUserId(actorUserId);
        event.setActorName(actorName);
        event.setNotes(notes);
        workshopJobEvents.save(event);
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
                .search(
                        bookingId,
                        technicianProfileId,
                        managerProfileId,
                        status,
                        pageable)
                .map(BookingAssignmentResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public BookingAssignmentResponseDTO getAssignment(Long id) {
        return new BookingAssignmentResponseDTO(
                assignments.findDetailedById(id)
                        .orElseThrow(() -> notFound("Booking assignment not found.")));
    }

    @Transactional(readOnly = true)
    public List<BookingAssignmentsResponseDTO> getAssignments(Long id) {
                List<BookingAssignment> ids = assignments.findByTechnicianProfile_Id(id)
                        .orElseThrow(() -> notFound("Booking assignments not found."));
                LocalDate today = LocalDate.now();
        List<BookingAssignmentsResponseDTO> res = new ArrayList<>();
        for(BookingAssignment book:ids)
        {
            if(today.equals(book.getBooking().getPreferredDate()))
            {
                String make = book.getBooking().getVehicle().getMake();
                String model = book.getBooking().getVehicle().getModel();
                String registrationNumber = book.getBooking().getVehicle().getRegistrationNumber();
                String time = book.getBooking().getPreferredTime();
                String service = book.getBooking().getServiceItem() != null
                        ? book.getBooking().getServiceItem().getName()
                        : book.getBooking().getServiceCatalog().getName();

                res.add(new BookingAssignmentsResponseDTO(
                        book.getId(),
                        book.getBooking().getId(),
                        book.getTechnicianProfile().getId(),
                        book.getAssignedByManager().getId(),
                        make + " " + model,
                        time,
                        registrationNumber,
                        service,
                        book.getStatus(),
                        book.getBooking().getStatus(),
                        book.getNotes(),
                        book.getBooking().getScheduledAt()));
            }
        }
        return res;
    }

    @Transactional
    public BookingAssignmentResponseDTO updateAssignment(
            Long id, BookingAssignmentRequestDTO request) {
        BookingAssignment assignment =
                assignments.findForUpdate(id)
                        .orElseThrow(() -> notFound("Booking assignment not found."));
        validateImmutableFields(assignment, request);
        applyUpdates(assignment, request);
        syncBookingStatus(assignment.getBooking(), assignment.getStatus());
        return new BookingAssignmentResponseDTO(assignments.saveAndFlush(assignment));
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

    private void applyUpdates(
            BookingAssignment assignment, BookingAssignmentRequestDTO request) {
        String status = request.getStatus() == null ? assignment.getStatus() : request.getStatus();
        assignment.setStatus(status);
        assignment.setNotes(clean(request.getNotes()));

        if ("in_progress".equals(status) || "completed".equals(status)) {
            if (request.getStartedAt() != null) assignment.setStartedAt(request.getStartedAt());
            if (assignment.getStartedAt() == null) assignment.setStartedAt(OffsetDateTime.now());
        } else if (request.getStartedAt() != null) {
            throw badRequest("Started time is valid only for in-progress or completed assignments.");
        }

        if ("completed".equals(status)) {
            if (request.getCompletedAt() != null)
                assignment.setCompletedAt(request.getCompletedAt());
            if (assignment.getCompletedAt() == null) assignment.setCompletedAt(OffsetDateTime.now());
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

    private void syncBookingStatus(Booking booking, String assignmentStatus) {
        if ("in_progress".equals(assignmentStatus)) {
            booking.setStatus("in_progress");
        } else if (("assigned".equals(assignmentStatus) || "accepted".equals(assignmentStatus))
                && ("requested".equals(booking.getStatus())
                        || "confirmed".equals(booking.getStatus()))) {
            booking.setStatus("assigned");
        }
    }

    private boolean isTerminal(String status) {
        return "completed".equals(status)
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
