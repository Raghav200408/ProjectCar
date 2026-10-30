package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class BookingInspectionRequestDTO {
    @NotNull @Positive private Long bookingId;
    @NotNull @Positive private Long checklistId;
    @NotNull @Positive private Long technicianProfileId;

    @Pattern(
            regexp = "pending|in_progress|completed",
            message = "Status must be pending, in_progress, or completed")
    private String status;

    private String overallNotes;
    private OffsetDateTime startedAt;
    private OffsetDateTime completedAt;
}
