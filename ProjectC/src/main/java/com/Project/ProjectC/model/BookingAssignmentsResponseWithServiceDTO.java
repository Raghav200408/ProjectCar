package com.Project.ProjectC.model;

import java.time.OffsetDateTime;

public record BookingAssignmentsResponseWithServiceDTO(
        Long assignmentId,
        Long bookingId,
        Long technicianProfileId,
        Long assignedByManagerId,
        String vehicle,
        String time,
        String registrationNumber,
        String service,
        String serviceId,
        String assignmentStatus,
        String bookingStatus,
        String notes,
        String customerNotes,
        String managerNotes,
        OffsetDateTime scheduledAt
) implements BookingAssignmentsResponse {}
