package com.Project.ProjectC.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record BookingAssignmentsResponseWithServiceDTO(
        Long assignmentId,
        Long bookingId,
        String bookingReference,
        Long technicianProfileId,
        Long assignedByManagerId,
        String vehicle,
        LocalDate preferredDate,
        String time,
        String registrationNumber,
        String service,
        String serviceId,
        String assignmentStatus,
        String bookingStatus,
        String notes,
        String customerNotes,
        String managerNotes,
        OffsetDateTime scheduledAt,
        ServiceLocationDTO location)
        implements BookingAssignmentsResponse {}
