package com.Project.ProjectC.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record BookingAssignmentsWithCatalogueResponseDTO(
        Long assignmentId,
        Long bookingId,
        String bookingReference,
        Long technicianProfileId,
        Long assignedByManagerId,
        String vehicle,
        LocalDate preferredDate,
        String time,
        String registrationNumber,
        String catalogue,
        String catalogueId,
        String assignmentStatus,
        String bookingStatus,
        String notes,
        String customerNotes,
        String managerNotes,
        OffsetDateTime scheduledAt,
        ServiceLocationDTO location)
        implements BookingAssignmentsResponse {}
