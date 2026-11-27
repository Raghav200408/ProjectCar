package com.Project.ProjectC.model;

import java.time.OffsetDateTime;

public record BookingAssignmentsWithCatalogueResponseDTO(
        Long assignmentId,
        Long bookingId,
        Long technicianProfileId,
        Long assignedByManagerId,
        String vehicle,
        String time,
        String registrationNumber,
        String catalogue,
        String catalogueId,
        String assignmentStatus,
        String bookingStatus,
        String notes,
        String customerNotes,
        String managerNotes,
        OffsetDateTime scheduledAt
) implements BookingAssignmentsResponse {}
