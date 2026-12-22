package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.BookingAssignment;
import com.Project.ProjectC.entity.BookingServiceSelection;
import com.Project.ProjectC.entity.TechnicianProfile;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.entity.Vehicle;
import com.Project.ProjectC.model.ScheduledJobDTO;
import com.Project.ProjectC.model.TechnicianScheduleDTO;
import com.Project.ProjectC.model.TechnicianScheduleResponseDTO;
import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.TechnicianProfileRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Builds the manager's technician schedule. Start and end times are calculated on read:
 * start = preferred date + preferred time, end = start + the sum of the services'
 * estimated_duration_minutes. Nothing is written to the database.
 */
@Service
@RequiredArgsConstructor
public class TechnicianScheduleService {
    static final int MAX_RANGE_DAYS = 31;
    /** Used for a service line that has no estimated_duration_minutes. */
    static final int DEFAULT_SERVICE_MINUTES = 60;
    /** Used when preferred_time cannot be read. */
    static final LocalTime DEFAULT_START = LocalTime.of(9, 0);

    private static final List<String> ENDED = List.of("cancelled", "rejected");
    private static final List<String> CLOSED_BOOKINGS = List.of("completed", "cancelled", "rejected");
    // "9:00 AM", "09:30 pm", "14:00", "9.30 AM"
    private static final Pattern TIME =
            Pattern.compile("^\\s*(\\d{1,2})[:.](\\d{2})\\s*([AaPp])?\\.?\\s*[Mm]?\\.?\\s*$");

    /** A recorded job shorter than this is treated as "times not recorded" (for example assigned -> completed in one tap). */
    static final int MIN_RECORDED_MINUTES = 5;
    /** A job that has not started this many minutes after its planned start is flagged "not started". */
    static final int NOT_STARTED_GRACE_MINUTES = 15;
    /** Recorded times up to this many minutes in the future are accepted (small clock differences). */
    static final int CLOCK_TOLERANCE_MINUTES = 5;

    private final BookingAssignmentRepository assignments;
    private final BookingRepository bookings;
    private final TechnicianProfileRepository technicians;
    private final com.Project.ProjectC.repository.WorkshopHolidayRepository holidays;

    /** Planned times are local; started_at / completed_at are converted to this zone before comparing. */
    @Value("${app.workshop-zone:Asia/Kolkata}")
    ZoneId zone = ZoneId.of("Asia/Kolkata");

    /** Replaced in tests. */
    Clock clock = Clock.systemUTC();

    @Transactional(readOnly = true)
    public TechnicianScheduleResponseDTO getSchedule(LocalDate from, LocalDate to, Long technicianProfileId) {
        if (from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The start date must be on or before the end date.");
        }
        if (ChronoUnit.DAYS.between(from, to) >= MAX_RANGE_DAYS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "The date range can be " + MAX_RANGE_DAYS + " days or less.");
        }

        List<TechnicianProfile> people = new ArrayList<>();
        if (technicianProfileId != null) {
            people.add(technicians.findWithUserById(technicianProfileId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Technician not found.")));
        } else {
            people.addAll(technicians.findAllActiveWithUser());
        }

        LocalDateTime now = LocalDateTime.ofInstant(clock.instant(), zone);
        Map<Long, List<ScheduledJobDTO>> jobsByTechnician = new LinkedHashMap<>();
        people.forEach(person -> jobsByTechnician.put(person.getId(), new ArrayList<>()));
        for (BookingAssignment assignment : assignments.findScheduled(from, to, ENDED, technicianProfileId)) {
            Long owner = assignment.getTechnicianProfile().getId();
            // An inactive technician can still hold jobs: show the jobs, do not hide them.
            if (!jobsByTechnician.containsKey(owner)) {
                technicians.findWithUserById(owner).ifPresent(people::add);
                jobsByTechnician.put(owner, new ArrayList<>());
            }
            jobsByTechnician.get(owner).add(toJob(assignment.getBooking(), assignment, now));
        }

        List<TechnicianScheduleDTO> rows = new ArrayList<>();
        for (TechnicianProfile person : people) {
            List<ScheduledJobDTO> jobs = jobsByTechnician.getOrDefault(person.getId(), List.of());
            rows.add(new TechnicianScheduleDTO(
                    person.getId(),
                    person.getUser().getId(),
                    fullName(person.getUser()),
                    person.getEmployeeCode(),
                    person.getSpecialization(),
                    person.getAvailabilityStatus(),
                    sorted(jobs)));
        }

        List<ScheduledJobDTO> unassigned = technicianProfileId != null
                ? List.of()
                : sorted(bookings.findUnassignedBetween(from, to, CLOSED_BOOKINGS, ENDED).stream()
                        .map(booking -> toJob(booking, null, now))
                        .toList());
        List<com.Project.ProjectC.model.HolidayResponseDTO> closed = holidays
                .findByHolidayDateBetweenOrderByHolidayDateAsc(from, to).stream()
                .map(day -> new com.Project.ProjectC.model.HolidayResponseDTO(day.getId(), day.getHolidayDate(), day.getName(), 0))
                .toList();
        return new TechnicianScheduleResponseDTO(from, to, rows, unassigned, closed);
    }

    private ScheduledJobDTO toJob(Booking booking, BookingAssignment assignment, LocalDateTime now) {
        LocalTime parsed = parseTime(booking.getPreferredTime());
        LocalDateTime plannedStart =
                LocalDateTime.of(booking.getPreferredDate(), parsed == null ? DEFAULT_START : parsed);
        Duration duration = duration(booking);
        LocalDateTime plannedEnd = plannedStart.plusMinutes(duration.minutes());
        String status = assignment == null ? null : assignment.getStatus();
        LocalDateTime startedAt = assignment == null ? null : recorded(assignment.getStartedAt(), booking, now);
        LocalDateTime completedAt = assignment == null ? null : recorded(assignment.getCompletedAt(), booking, now);
        Times times = times(status, plannedStart, plannedEnd, duration.minutes(), startedAt, completedAt, now);
        Vehicle vehicle = booking.getVehicle();
        return new ScheduledJobDTO(
                assignment == null ? null : assignment.getId(),
                booking.getId(),
                booking.getBookingReference(),
                vehicle == null ? null : Stream.of(vehicle.getMake(), vehicle.getModel())
                        .filter(value -> value != null && !value.isBlank())
                        .collect(Collectors.joining(" ")),
                vehicle == null ? null : vehicle.getRegistrationNumber(),
                booking.getCustomer() == null ? null : fullName(booking.getCustomer()),
                booking.getServiceDisplayName(),
                booking.getPreferredDate(),
                booking.getPreferredTime(),
                times.start(),
                times.end(),
                (int) ChronoUnit.MINUTES.between(times.start(), times.end()),
                plannedStart,
                plannedEnd,
                duration.minutes(),
                duration.estimated(),
                parsed == null,
                times.actualStart(),
                times.actualEnd(),
                times.source(),
                times.runningLate(),
                times.notStarted(),
                status,
                booking.getStatus());
    }

    record Times(
            LocalDateTime start,
            LocalDateTime end,
            LocalDateTime actualStart,
            LocalDateTime actualEnd,
            String source,
            boolean runningLate,
            boolean notStarted) {}

    /**
     * Chooses the times to draw from the job STATE, not from the date:
     * not started -> plan; in progress / paused -> started_at to max(now, started_at + estimate);
     * completed -> started_at to completed_at. Unusable recorded times fall back to the plan.
     */
    static Times times(
            String status,
            LocalDateTime plannedStart,
            LocalDateTime plannedEnd,
            int plannedMinutes,
            LocalDateTime startedAt,
            LocalDateTime completedAt,
            LocalDateTime now) {
        if ("in_progress".equals(status) || "paused".equals(status)) {
            if (startedAt == null) {
                return new Times(plannedStart, plannedEnd, null, null, "not_recorded", false, false);
            }
            LocalDateTime expectedEnd = startedAt.plusMinutes(plannedMinutes);
            LocalDateTime end = now.isAfter(expectedEnd) ? now : expectedEnd;
            return new Times(startedAt, end, startedAt, null, "running", now.isAfter(expectedEnd), false);
        }
        if ("completed".equals(status)) {
            if (startedAt == null
                    || completedAt == null
                    || ChronoUnit.MINUTES.between(startedAt, completedAt) < MIN_RECORDED_MINUTES) {
                return new Times(plannedStart, plannedEnd, startedAt, completedAt, "not_recorded", false, false);
            }
            return new Times(startedAt, completedAt, startedAt, completedAt, "actual", false, false);
        }
        // assigned, accepted, or no technician yet
        boolean late = now.isAfter(plannedStart.plusMinutes(NOT_STARTED_GRACE_MINUTES));
        return new Times(plannedStart, plannedEnd, null, null, "planned", false, late);
    }

    /**
     * A recorded time in local workshop time, or null when it cannot be trusted:
     * in the future (more than a small clock difference) or before the booking day.
     */
    private LocalDateTime recorded(OffsetDateTime value, Booking booking, LocalDateTime now) {
        if (value == null) return null;
        LocalDateTime local = value.atZoneSameInstant(zone).toLocalDateTime();
        if (local.isAfter(now.plusMinutes(CLOCK_TOLERANCE_MINUTES))) return null;
        if (local.toLocalDate().isBefore(booking.getPreferredDate())) return null;
        return local;
    }

    private record Duration(int minutes, boolean estimated) {}

    /** Sum of the selected services; the booking's own service for bookings made before selections existed. */
    private static Duration duration(Booking booking) {
        List<Integer> lines = new ArrayList<>();
        if (!booking.getServiceSelections().isEmpty()) {
            for (BookingServiceSelection selection : booking.getServiceSelections()) {
                lines.add(selection.getServiceItem() != null
                        ? selection.getServiceItem().getEstimatedDurationMinutes()
                        : selection.getServiceCatalog() == null
                                ? null
                                : selection.getServiceCatalog().getEstimatedDurationMinutes());
            }
        } else if (booking.getServiceItem() != null) {
            lines.add(booking.getServiceItem().getEstimatedDurationMinutes());
        } else if (booking.getServiceCatalog() != null) {
            lines.add(booking.getServiceCatalog().getEstimatedDurationMinutes());
        } else {
            lines.add(null);
        }
        int total = 0;
        boolean estimated = false;
        for (Integer minutes : lines) {
            if (minutes == null || minutes <= 0) {
                total += DEFAULT_SERVICE_MINUTES;
                estimated = true;
            } else {
                total += minutes;
            }
        }
        return new Duration(total, estimated);
    }

    /** Reads the free-text preferred_time. Returns null when it cannot be read. */
    static LocalTime parseTime(String text) {
        if (text == null) return null;
        if ("morning".equalsIgnoreCase(text)) return LocalTime.of(9, 0);
        if ("afternoon".equalsIgnoreCase(text)) return LocalTime.of(13, 0);
        if ("evening".equalsIgnoreCase(text)) return LocalTime.of(17, 0);
        Matcher match = TIME.matcher(text);
        if (!match.matches()) return null;
        int hour = Integer.parseInt(match.group(1));
        int minute = Integer.parseInt(match.group(2));
        String half = match.group(3);
        if (minute > 59) return null;
        if (half != null) {
            if (hour < 1 || hour > 12) return null;
            boolean pm = half.equalsIgnoreCase("p");
            hour = hour % 12 + (pm ? 12 : 0);
        } else if (hour > 23) {
            return null;
        }
        return LocalTime.of(hour, minute);
    }

    private static List<ScheduledJobDTO> sorted(List<ScheduledJobDTO> jobs) {
        return jobs.stream()
                .sorted(Comparator.comparing(ScheduledJobDTO::start).thenComparing(ScheduledJobDTO::bookingId))
                .toList();
    }

    private static String fullName(User user) {
        return Stream.of(user.getFirstName(), user.getLastName())
                .filter(value -> value != null && !value.isBlank())
                .collect(Collectors.joining(" "));
    }
}
