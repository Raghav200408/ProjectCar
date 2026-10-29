package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.BookingAssignment;

import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
public class BookingAssignmentResponseDTO {
    private final Long id;
    private final Long bookingId;
    private final String bookingReference;
    private final Long technicianProfileId;
    private final Long technicianUserId;
    private final String technicianEmployeeCode;
    private final Long assignedByManagerId;
    private final Long managerUserId;
    private final String managerEmployeeCode;
    private final OffsetDateTime assignedAt;
    private final String status;
    private final String notes;
    private final OffsetDateTime startedAt;
    private final OffsetDateTime completedAt;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public BookingAssignmentResponseDTO(BookingAssignment assignment) {
        id = assignment.getId();
        bookingId = assignment.getBooking().getId();
        bookingReference = assignment.getBooking().getBookingReference();
        technicianProfileId = assignment.getTechnicianProfile().getId();
        technicianUserId = assignment.getTechnicianProfile().getUser().getId();
        technicianEmployeeCode = assignment.getTechnicianProfile().getEmployeeCode();
        assignedByManagerId = assignment.getAssignedByManager().getId();
        managerUserId = assignment.getAssignedByManager().getUser().getId();
        managerEmployeeCode = assignment.getAssignedByManager().getEmployeeCode();
        assignedAt = assignment.getAssignedAt();
        status = assignment.getStatus();
        notes = assignment.getNotes();
        startedAt = assignment.getStartedAt();
        completedAt = assignment.getCompletedAt();
        createdAt = assignment.getCreatedAt();
        updatedAt = assignment.getUpdatedAt();
    }
}
