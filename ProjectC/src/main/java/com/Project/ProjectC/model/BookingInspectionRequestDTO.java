package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
public class BookingInspectionRequestDTO {
    @NotNull @Positive private Long bookingId;
    @NotNull @Positive private Long checklistId;
    @Positive private Long checklistItemId;
    @NotNull @Positive private Long technicianProfileId;

    @Pattern(
            regexp = "pending|in_progress|completed",
            message = "Status must be pending, in_progress, or completed")
    private String status;

    private String imageBase64;
    @Pattern(
            regexp = "not_checked|good|attention_required|critical|suggest_upgrade|urgent_upgrade|client_concern|not_applicable|done|replaced",
            message = "Invalid inspection result")
    private String result;
    private String technicianNotes;
    private List<@Valid BookingInspectionMeasurementRequestDTO> measurements;
    private OffsetDateTime startedAt;
    private OffsetDateTime completedAt;
}
