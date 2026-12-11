package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.*;
import com.Project.ProjectC.repository.*;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {
    @Mock TechnicianAttendanceRepository attendance;
    @Mock TechnicianProfileRepository technicians;
    @Mock BookingAssignmentRepository assignments;
    @Mock WorkshopHolidayRepository holidays;
    @Mock BookingDateRules dateRules;
    @InjectMocks AttendanceService service;

    static final LocalDate TODAY = LocalDate.of(2026, 12, 4); // Friday
    TechnicianProfile ravi;

    @BeforeEach
    void setUp() {
        service.clock = Clock.fixed(Instant.parse("2026-12-04T06:00:00Z"), ZoneOffset.UTC);
        lenient().when(dateRules.today()).thenReturn(TODAY);
        User user = new User(); user.setId(21L); user.setFirstName("Ravi"); user.setLastName("Teja");
        ravi = new TechnicianProfile(); ravi.setId(7L); ravi.setUser(user); ravi.setEmployeeCode("T-7");
        lenient().when(technicians.findById(7L)).thenReturn(Optional.of(ravi));
        lenient().when(attendance.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));
    }

    private BookingAssignment job(long id, String time) {
        Booking booking = new Booking();
        booking.setId(100 + id); booking.setBookingReference("BK-" + id); booking.setPreferredDate(TODAY);
        booking.setPreferredTime(time); booking.setStatus("assigned");
        BookingAssignment assignment = new BookingAssignment();
        assignment.setId(id); assignment.setBooking(booking); assignment.setTechnicianProfile(ravi); assignment.setStatus("assigned");
        return assignment;
    }

    @Test
    void absentReturnsOpenJobsToReassign() {
        when(assignments.findScheduled(eq(TODAY), eq(TODAY), anyCollection(), eq(7L)))
                .thenReturn(List.of(job(2, "02:00 PM"), job(1, "10:00 AM")));
        AttendanceMarkResultDTO result = service.mark(7L, TODAY, new AttendanceMarkRequestDTO("absent", null, " sick "), 5L);

        assertEquals("absent", result.record().status());
        assertEquals("sick", result.record().note());
        assertEquals(2, result.record().openJobs());
        // Sorted by time text; the manager sees the morning job first.
        assertEquals(List.of("BK-1", "BK-2"), result.jobs().stream().map(AttendanceJobDTO::bookingReference).toList());
    }

    @Test
    void presentReturnsNoJobsAndUpdatesExistingMark() {
        TechnicianAttendance old = new TechnicianAttendance();
        old.setTechnicianProfile(ravi); old.setAttendanceDate(TODAY); old.setStatus("half_day"); old.setHalf("first_half");
        when(attendance.findByTechnicianProfile_IdAndAttendanceDate(7L, TODAY)).thenReturn(Optional.of(old));

        AttendanceMarkResultDTO result = service.mark(7L, TODAY, new AttendanceMarkRequestDTO("present", "first_half", null), 5L);

        assertSame(old, captureSaved());
        assertEquals("present", old.getStatus());
        assertNull(old.getHalf());
        assertTrue(result.jobs().isEmpty());
        verifyNoInteractions(assignments);
    }

    @Test
    void halfDayNeedsHalf() {
        assertThrows(ResponseStatusException.class,
                () -> service.mark(7L, TODAY, new AttendanceMarkRequestDTO("half_day", null, null), 5L));
    }

    @Test
    void refusesFutureSundayAndHoliday() {
        assertThrows(ResponseStatusException.class,
                () -> service.mark(7L, TODAY.plusDays(1), new AttendanceMarkRequestDTO("present", null, null), 5L));
        assertThrows(ResponseStatusException.class,
                () -> service.mark(7L, LocalDate.of(2026, 11, 29), new AttendanceMarkRequestDTO("present", null, null), 5L));
        WorkshopHoliday holiday = new WorkshopHoliday(); holiday.setName("Festival");
        when(holidays.findByHolidayDate(TODAY)).thenReturn(Optional.of(holiday));
        assertThrows(ResponseStatusException.class,
                () -> service.mark(7L, TODAY, new AttendanceMarkRequestDTO("present", null, null), 5L));
        verify(attendance, never()).saveAndFlush(any());
    }

    @Test
    void markAllPresentSkipsMarkedTechnicians() {
        TechnicianProfile other = new TechnicianProfile(); other.setId(8L);
        TechnicianAttendance existing = new TechnicianAttendance(); existing.setTechnicianProfile(ravi); existing.setStatus("absent");
        when(attendance.findByAttendanceDate(TODAY)).thenReturn(List.of(existing));
        when(technicians.findAllActiveWithUser()).thenReturn(List.of(ravi, other));

        assertEquals(1, service.markAllPresent(TODAY, 5L).marked());
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<TechnicianAttendance>> saved = ArgumentCaptor.forClass(List.class);
        verify(attendance).saveAll(saved.capture());
        assertEquals(8L, saved.getValue().get(0).getTechnicianProfile().getId());
        assertEquals("absent", existing.getStatus());
    }

    @Test
    void sheetListsClosedDaysAndCountsJobsOnAbsentDays() {
        LocalDate monday = LocalDate.of(2026, 11, 30);
        TechnicianAttendance absent = new TechnicianAttendance();
        absent.setTechnicianProfile(ravi); absent.setAttendanceDate(TODAY); absent.setStatus("absent");
        when(attendance.findByAttendanceDateBetween(monday, monday.plusDays(6))).thenReturn(List.of(absent));
        when(assignments.findScheduled(eq(monday), eq(monday.plusDays(6)), anyCollection(), isNull()))
                .thenReturn(List.of(job(1, "10:00 AM"), job(2, "11:00 AM")));
        when(technicians.findAllActiveWithUser()).thenReturn(List.of(ravi));

        AttendanceSheetDTO sheet = service.sheet(monday, monday.plusDays(6));

        assertEquals(List.of(new AttendanceClosedDayDTO(LocalDate.of(2026, 12, 6), "Sunday")), sheet.closedDays());
        assertEquals(2, sheet.records().get(0).openJobs());
        assertEquals("Ravi Teja", sheet.technicians().get(0).name());
        assertEquals(TODAY, sheet.today());
    }

    @Test
    void sheetRefusesLongRange() {
        assertThrows(ResponseStatusException.class, () -> service.sheet(TODAY, TODAY.plusDays(62)));
    }

    private TechnicianAttendance markOn(LocalDate date, String status) {
        TechnicianAttendance mark = new TechnicianAttendance();
        mark.setTechnicianProfile(ravi); mark.setAttendanceDate(date); mark.setStatus(status);
        return mark;
    }

    @Test
    void summaryCountsWorkingDaysUpToToday() {
        // Mon 30 Nov – Sun 6 Dec; today is Fri 4 Dec; Wed 2 Dec is a holiday.
        LocalDate monday = LocalDate.of(2026, 11, 30);
        WorkshopHoliday holiday = new WorkshopHoliday(); holiday.setHolidayDate(monday.plusDays(2)); holiday.setName("Festival");
        when(holidays.findByHolidayDateBetweenOrderByHolidayDateAsc(monday, TODAY)).thenReturn(List.of(holiday));
        when(attendance.findByAttendanceDateBetween(monday, TODAY)).thenReturn(List.of(
                markOn(monday, "present"),
                markOn(monday.plusDays(1), "half_day"),
                markOn(monday.plusDays(2), "present"), // on the holiday: not counted
                markOn(monday.plusDays(3), "absent")));
        TechnicianProfile other = new TechnicianProfile(); other.setId(8L);
        when(technicians.findAllActiveWithUser()).thenReturn(List.of(ravi, other));

        AttendanceSummaryDTO summary = service.summary(monday, monday.plusDays(6));

        assertEquals(TODAY, summary.countedTo());
        assertEquals(4, summary.workingDays()); // Mon, Tue, Thu, Fri
        AttendanceSummaryRowDTO row = summary.technicians().get(0);
        assertEquals(1, row.present());
        assertEquals(1, row.halfDays());
        assertEquals(1, row.absent());
        assertEquals(1, row.notMarked());
        assertEquals(1.5, row.daysWorked());
        assertEquals(37.5, row.attendancePercent());
        assertEquals(4, summary.technicians().get(1).notMarked());
    }

    @Test
    void summaryOfFuturePeriodCountsNothing() {
        when(technicians.findAllActiveWithUser()).thenReturn(List.of(ravi));
        AttendanceSummaryDTO summary = service.summary(TODAY.plusDays(3), TODAY.plusDays(10));
        assertEquals(0, summary.workingDays());
        assertNull(summary.technicians().get(0).attendancePercent());
    }

    private TechnicianAttendance captureSaved() {
        ArgumentCaptor<TechnicianAttendance> saved = ArgumentCaptor.forClass(TechnicianAttendance.class);
        verify(attendance).saveAndFlush(saved.capture());
        return saved.getValue();
    }
}
