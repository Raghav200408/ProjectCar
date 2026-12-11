package com.Project.ProjectC.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One booking placed on the technician schedule. All times are local workshop times.
 *
 * <p>start/end are the times to draw. They come from the job state (timeSource):
 * planned = booking time + estimate; actual = started_at to completed_at;
 * running = started_at to the later of now and started_at + estimate;
 * not_recorded = the job is started or done, but its recorded times cannot be used, so the plan is drawn.
 */
public record ScheduledJobDTO(
        Long assignmentId,
        Long bookingId,
        String bookingReference,
        String vehicle,
        String registrationNumber,
        String customerName,
        String serviceName,
        LocalDate date,
        String preferredTime,
        LocalDateTime start,
        LocalDateTime end,
        int durationMinutes,
        LocalDateTime plannedStart,
        LocalDateTime plannedEnd,
        int plannedMinutes,
        boolean durationEstimated,
        boolean timeUnknown,
        LocalDateTime actualStart,
        LocalDateTime actualEnd,
        String timeSource,
        boolean runningLate,
        boolean notStarted,
        String assignmentStatus,
        String bookingStatus) {}
