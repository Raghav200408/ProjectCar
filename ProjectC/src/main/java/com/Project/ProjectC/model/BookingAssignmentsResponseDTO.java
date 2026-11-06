package com.Project.ProjectC.model;

public record BookingAssignmentsResponseDTO(
        Long assignmentId,
        Long bookingId,
        Long technicianProfileId,
        Long assignedByManagerId,
        String vehicle,
        String time,
        String registrationNumber,
        String service,
        String assignmentStatus,
        String bookingStatus,
        String notes,
        java.time.OffsetDateTime scheduledAt
) {}
