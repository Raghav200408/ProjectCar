package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.BookingInspection;

import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
public class BookingInspectionResponseDTO {
    private final Long id;
    private final Long bookingId;
    private final String bookingReference;
    private final Long checklistId;
    private final String checklistName;
    private final Long technicianProfileId;
    private final Long technicianUserId;
    private final String technicianEmployeeCode;
    private final String status;
    private final String overallNotes;
    private final OffsetDateTime startedAt;
    private final OffsetDateTime completedAt;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public BookingInspectionResponseDTO(BookingInspection inspection) {
        id = inspection.getId();
        bookingId = inspection.getBooking().getId();
        bookingReference = inspection.getBooking().getBookingReference();
        checklistId = inspection.getChecklist().getId();
        checklistName = inspection.getChecklist().getName();
        technicianProfileId = inspection.getTechnicianProfile().getId();
        technicianUserId = inspection.getTechnicianProfile().getUser().getId();
        technicianEmployeeCode = inspection.getTechnicianProfile().getEmployeeCode();
        status = inspection.getStatus();
        overallNotes = inspection.getOverallNotes();
        startedAt = inspection.getStartedAt();
        completedAt = inspection.getCompletedAt();
        createdAt = inspection.getCreatedAt();
        updatedAt = inspection.getUpdatedAt();
    }
}
