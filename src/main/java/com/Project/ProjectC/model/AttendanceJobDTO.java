package com.Project.ProjectC.model;

import java.time.LocalDate;

/** A job of a technician on a day the technician is absent or on half day. The manager can reassign it. */
public record AttendanceJobDTO(
        Long assignmentId,
        Long bookingId,
        String bookingReference,
        LocalDate date,
        String preferredTime,
        String vehicle,
        String customerName,
        String serviceName,
        String assignmentStatus,
        String bookingStatus) {}
