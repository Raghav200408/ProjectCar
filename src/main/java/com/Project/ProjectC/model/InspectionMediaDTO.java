package com.Project.ProjectC.model;

import java.time.OffsetDateTime;

/** videoUrl / posterUrl are signed Cloudinary links, given only to people who may see this booking. */
public record InspectionMediaDTO(
        Long id,
        Long bookingId,
        Long checklistItemId,
        String checkName,
        String kind,
        Double durationSeconds,
        Long sizeBytes,
        String videoUrl,
        String posterUrl,
        Long technicianProfileId,
        String technicianName,
        OffsetDateTime createdAt) {}
