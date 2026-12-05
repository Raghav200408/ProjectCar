package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.BookingAssignment;
import com.Project.ProjectC.entity.BookingServiceSelection;
import com.Project.ProjectC.entity.TechnicianAttendance;
import com.Project.ProjectC.entity.TechnicianProfile;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.entity.WorkshopHoliday;
import com.Project.ProjectC.model.*;
import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.repository.TechnicianAttendanceRepository;
import com.Project.ProjectC.repository.TechnicianProfileRepository;
import com.Project.ProjectC.repository.WorkshopHolidayRepository;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Daily attendance that the manager marks for each technician: present, absent or half day.
 * Rules: today or a past day only; not on a Sunday or a workshop holiday; no row means "not marked".
 * For absent and half day we return the technician's open jobs on that day, so the manager can reassign them.
 */
@Service
@RequiredArgsConstructor
public class AttendanceService {
    static final int MAX_RANGE_DAYS = 62;
    /** Jobs that still need a technician. */
    private static final List<String> DONE = List.of("completed", "cancelled", "rejected");
    private static final Set<String> NEEDS_COVER = Set.of("absent", "half_day");

    private final TechnicianAttendanceRepository attendance;
    private final TechnicianProfileRepository technicians;
    private final BookingAssignmentRepository assignments;
    private final WorkshopHolidayRepository holidays;
    private final BookingDateRules dateRules;

    /** Replaced in tests. */
    Clock clock = Clock.systemUTC();

    @Transactional(readOnly = true)
    public AttendanceSheetDTO sheet(LocalDate from, LocalDate to) {
        if (from == null || to == null) throw badRequest("Select a start date and an end date.");
        if (from.isAfter(to)) throw badRequest("The start date must be on or before the end date.");
        if (ChronoUnit.DAYS.between(from, to) >= MAX_RANGE_DAYS) {
            throw badRequest("The date range can be " + MAX_RANGE_DAYS + " days or less.");
        }
        List<AttendanceClosedDayDTO> closed = new ArrayList<>();
        Map<LocalDate, String> holidayNames = holidays.findByHolidayDateBetweenOrderByHolidayDateAsc(from, to).stream()
                .collect(Collectors.toMap(WorkshopHoliday::getHolidayDate, WorkshopHoliday::getName, (a, b) -> a));
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            if (day.getDayOfWeek() == DayOfWeek.SUNDAY) closed.add(new AttendanceClosedDayDTO(day, "Sunday"));
            else if (holidayNames.containsKey(day)) closed.add(new AttendanceClosedDayDTO(day, holidayNames.get(day)));
        }

        List<TechnicianAttendance> marks = attendance.findByAttendanceDateBetween(from, to);
        Map<String, Integer> openJobs = new HashMap<>();
        if (marks.stream().anyMatch(mark -> NEEDS_COVER.contains(mark.getStatus()))) {
            for (BookingAssignment job : assignments.findScheduled(from, to, DONE, null)) {
                openJobs.merge(key(job.getTechnicianProfile().getId(), job.getBooking().getPreferredDate()), 1, Integer::sum);
            }
        }
        List<AttendanceRecordDTO> records = marks.stream()
                .sorted(Comparator.comparing(TechnicianAttendance::getAttendanceDate))
                .map(mark -> toRecord(mark, NEEDS_COVER.contains(mark.getStatus())
                        ? openJobs.getOrDefault(key(mark.getTechnicianProfile().getId(), mark.getAttendanceDate()), 0)
                        : 0))
                .toList();
        List<AttendanceTechnicianDTO> people = technicians.findAllActiveWithUser().stream()
                .map(AttendanceService::toTechnician)
                .toList();
        return new AttendanceSheetDTO(from, to, dateRules.today(), closed, people, records);
    }

    static final int MAX_SUMMARY_DAYS = 400;

    /** Totals for each active technician between two dates (both included). Future days are not counted. */
    @Transactional(readOnly = true)
    public AttendanceSummaryDTO summary(LocalDate from, LocalDate to) {
        if (from == null || to == null) throw badRequest("Select a start date and an end date.");
        if (from.isAfter(to)) throw badRequest("The start date must be on or before the end date.");
        if (ChronoUnit.DAYS.between(from, to) >= MAX_SUMMARY_DAYS) {
            throw badRequest("The period can be " + MAX_SUMMARY_DAYS + " days or less.");
        }
        LocalDate today = dateRules.today();
        LocalDate end = to.isAfter(today) ? today : to;
        List<TechnicianProfile> people = technicians.findAllActiveWithUser();
        if (end.isBefore(from)) {
            return new AttendanceSummaryDTO(from, to, end, 0, people.stream().map(t -> row(t, 0, new int[3])).toList());
        }

        Set<LocalDate> holidayDays = holidays.findByHolidayDateBetweenOrderByHolidayDateAsc(from, end).stream()
                .map(WorkshopHoliday::getHolidayDate)
                .collect(Collectors.toSet());
        Set<LocalDate> workingDays = new HashSet<>();
        for (LocalDate day = from; !day.isAfter(end); day = day.plusDays(1)) {
            if (day.getDayOfWeek() != DayOfWeek.SUNDAY && !holidayDays.contains(day)) workingDays.add(day);
        }
        // counts[0] present, [1] half day, [2] absent. A mark on a day that later became a holiday is not counted.
        Map<Long, int[]> counts = new HashMap<>();
        for (TechnicianAttendance mark : attendance.findByAttendanceDateBetween(from, end)) {
            if (!workingDays.contains(mark.getAttendanceDate())) continue;
            int index = switch (mark.getStatus()) {
                case "present" -> 0;
                case "half_day" -> 1;
                case "absent" -> 2;
                default -> -1;
            };
            if (index >= 0) counts.computeIfAbsent(mark.getTechnicianProfile().getId(), id -> new int[3])[index]++;
        }
        int total = workingDays.size();
        List<AttendanceSummaryRowDTO> rows = people.stream()
                .map(technician -> row(technician, total, counts.getOrDefault(technician.getId(), new int[3])))
                .toList();
        return new AttendanceSummaryDTO(from, to, end, total, rows);
    }

    private static AttendanceSummaryRowDTO row(TechnicianProfile technician, int workingDays, int[] count) {
        AttendanceTechnicianDTO person = toTechnician(technician);
        double worked = count[0] + count[1] / 2.0;
        int notMarked = Math.max(0, workingDays - count[0] - count[1] - count[2]);
        Double percent = workingDays == 0 ? null : Math.round(worked * 1000.0 / workingDays) / 10.0;
        return new AttendanceSummaryRowDTO(person.profileId(), person.name(), person.employeeCode(), person.specialization(),
                count[0], count[1], count[2], notMarked, worked, percent);
    }

    @Transactional
    public AttendanceMarkResultDTO mark(Long technicianProfileId, LocalDate date, AttendanceMarkRequestDTO request, Long managerUserId) {
        checkDay(date);
        TechnicianProfile technician = technicians.findById(technicianProfileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Technician not found."));
        boolean halfDay = "half_day".equals(request.status());
        if (halfDay && request.half() == null) throw badRequest("Select the first half or the second half.");

        TechnicianAttendance mark = attendance.findByTechnicianProfile_IdAndAttendanceDate(technicianProfileId, date)
                .orElseGet(TechnicianAttendance::new);
        mark.setTechnicianProfile(technician);
        mark.setAttendanceDate(date);
        mark.setStatus(request.status());
        mark.setHalf(halfDay ? request.half() : null);
        mark.setNote(request.note() == null || request.note().isBlank() ? null : request.note().trim());
        mark.setMarkedByUserId(managerUserId);
        mark.setMarkedAt(OffsetDateTime.now(clock));
        mark = attendance.saveAndFlush(mark);

        List<AttendanceJobDTO> jobs = NEEDS_COVER.contains(mark.getStatus()) ? openJobs(technicianProfileId, date) : List.of();
        return new AttendanceMarkResultDTO(toRecord(mark, jobs.size()), jobs);
    }

    @Transactional
    public void clear(Long technicianProfileId, LocalDate date) {
        attendance.findByTechnicianProfile_IdAndAttendanceDate(technicianProfileId, date).ifPresent(attendance::delete);
    }

    /** Marks every active technician with no mark on that day as present. Existing marks do not change. */
    @Transactional
    public MarkAllPresentResultDTO markAllPresent(LocalDate date, Long managerUserId) {
        checkDay(date);
        Set<Long> marked = attendance.findByAttendanceDate(date).stream()
                .map(mark -> mark.getTechnicianProfile().getId())
                .collect(Collectors.toSet());
        OffsetDateTime now = OffsetDateTime.now(clock);
        List<TechnicianAttendance> added = technicians.findAllActiveWithUser().stream()
                .filter(technician -> !marked.contains(technician.getId()))
                .map(technician -> {
                    TechnicianAttendance mark = new TechnicianAttendance();
                    mark.setTechnicianProfile(technician);
                    mark.setAttendanceDate(date);
                    mark.setStatus("present");
                    mark.setMarkedByUserId(managerUserId);
                    mark.setMarkedAt(now);
                    return mark;
                })
                .toList();
        attendance.saveAll(added);
        return new MarkAllPresentResultDTO(added.size());
    }

    @Transactional(readOnly = true)
    public List<AttendanceJobDTO> openJobs(Long technicianProfileId, LocalDate date) {
        return assignments.findScheduled(date, date, DONE, technicianProfileId).stream()
                .sorted(Comparator.comparing(
                        (BookingAssignment job) -> TechnicianScheduleService.parseTime(job.getBooking().getPreferredTime()),
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(AttendanceService::toJob)
                .toList();
    }

    private void checkDay(LocalDate date) {
        if (date.isAfter(dateRules.today())) throw badRequest("You can mark attendance for today or a past day only.");
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) throw badRequest("The workshop is closed on Sundays.");
        holidays.findByHolidayDate(date).ifPresent(holiday -> {
            throw badRequest("The workshop is closed on this day (" + holiday.getName() + ").");
        });
    }

    private static String key(Long technicianProfileId, LocalDate date) {
        return technicianProfileId + "|" + date;
    }

    private static AttendanceRecordDTO toRecord(TechnicianAttendance mark, int openJobs) {
        return new AttendanceRecordDTO(mark.getTechnicianProfile().getId(), mark.getAttendanceDate(), mark.getStatus(),
                mark.getHalf(), mark.getNote(), mark.getMarkedAt(), openJobs);
    }

    private static AttendanceTechnicianDTO toTechnician(TechnicianProfile technician) {
        User user = technician.getUser();
        String name = user == null ? null : join(" ", user.getFirstName(), user.getLastName());
        return new AttendanceTechnicianDTO(technician.getId(), name, technician.getEmployeeCode(),
                technician.getSpecialization(), technician.getAvailabilityStatus());
    }

    private static AttendanceJobDTO toJob(BookingAssignment job) {
        Booking booking = job.getBooking();
        String vehicle = booking.getVehicle() == null ? null : join(" ",
                booking.getVehicle().getMake(), booking.getVehicle().getModel(), booking.getVehicle().getRegistrationNumber());
        String customer = booking.getCustomer() == null ? null : join(" ",
                booking.getCustomer().getFirstName(), booking.getCustomer().getLastName());
        return new AttendanceJobDTO(job.getId(), booking.getId(), booking.getBookingReference(), booking.getPreferredDate(),
                booking.getPreferredTime(), vehicle, customer, serviceName(booking), job.getStatus(), booking.getStatus());
    }

    private static String serviceName(Booking booking) {
        if (!booking.getServiceSelections().isEmpty()) {
            return booking.getServiceSelections().stream()
                    .map(AttendanceService::selectionName)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(", "));
        }
        if (booking.getServiceItem() != null) return booking.getServiceItem().getName();
        return booking.getServiceCatalog() == null ? null : booking.getServiceCatalog().getName();
    }

    private static String selectionName(BookingServiceSelection selection) {
        if (selection.getServiceItem() != null) return selection.getServiceItem().getName();
        return selection.getServiceCatalog() == null ? null : selection.getServiceCatalog().getName();
    }

    private static String join(String separator, String... parts) {
        return Stream.of(parts).filter(part -> part != null && !part.isBlank()).collect(Collectors.joining(separator));
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
