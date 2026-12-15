package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class BookingAssignmentRequestDTO {
    @NotNull @Positive private Long bookingId;
    @Positive private Long technicianProfileId;
    private Boolean assignToSelf;
    @NotNull @Positive private Long assignedByManagerId;

    @Pattern(
            regexp = "assigned|accepted|rejected|in_progress|paused|completed|cancelled",
            message = "Invalid assignment status")
    private String status;

    private String notes;
    @Size(max = 2000) private String pauseReason;
    private OffsetDateTime startedAt;
    private OffsetDateTime completedAt;
    // true = reassign: cancel the booking's current technician assignment(s) first.
    private Boolean replaceExisting;
}
