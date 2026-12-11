package com.Project.ProjectC.model;

/** An open booking on a day that is now a holiday. The manager must move it. */
public record AffectedBookingDTO(
        Long bookingId,
        String bookingReference,
        String preferredTime,
        String customerName,
        String vehicle,
        String status) {}
