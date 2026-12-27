package com.Project.ProjectC.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public interface BookingAssignmentsResponse {
    Long assignmentId();

    Long bookingId();

    String bookingReference();

    Long technicianProfileId();

    Long assignedByManagerId();

    String vehicle();

    LocalDate preferredDate();

    String time();

    String registrationNumber();

    String assignmentStatus();

    String bookingStatus();

    String notes();

    String customerNotes();

    String managerNotes();

    OffsetDateTime scheduledAt();

    /** Where the job is. Null for bookings without a location. */
    ServiceLocationDTO location();
}
