package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.ScheduledJobDTO;
import com.Project.ProjectC.model.TechnicianScheduleResponseDTO;
import com.Project.ProjectC.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class TechnicianScheduleServiceTest {
    @Mock BookingAssignmentRepository assignments;
    @Mock BookingRepository bookings;
    @Mock TechnicianProfileRepository technicians;
    @Mock WorkshopHolidayRepository holidays;
    @InjectMocks TechnicianScheduleService service;

    private static final LocalDate DAY = LocalDate.of(2026, 12, 3);

    @Test
    void parsesCommonTimeFormats() {
        assertEquals(LocalTime.of(9, 0), TechnicianScheduleService.parseTime("09:00 AM"));
        assertEquals(LocalTime.of(14, 30), TechnicianScheduleService.parseTime("2:30 pm"));
        assertEquals(LocalTime.of(12, 0), TechnicianScheduleService.parseTime("12:00 PM"));
        assertEquals(LocalTime.of(0, 15), TechnicianScheduleService.parseTime("12:15 AM"));
        assertEquals(LocalTime.of(16, 0), TechnicianScheduleService.parseTime("16:00"));
        assertEquals(LocalTime.of(9, 0), TechnicianScheduleService.parseTime("morning"));
        assertEquals(LocalTime.of(13, 0), TechnicianScheduleService.parseTime("afternoon"));
        assertEquals(LocalTime.of(17, 0), TechnicianScheduleService.parseTime("evening"));
        assertNull(TechnicianScheduleService.parseTime("13:00 PM"));
        assertNull(TechnicianScheduleService.parseTime(null));
    }

    @Test
    void endIsStartPlusSumOfServiceMinutes() {
        TechnicianProfile ravi = technician(7L, "Ravi");
        Booking booking = booking(50L, "11:00 AM");
        booking.getServiceSelections().add(selection(booking, item(60)));
        booking.getServiceSelections().add(selection(booking, item(45)));
        when(technicians.findAllActiveWithUser()).thenReturn(List.of(ravi));
        when(assignments.findScheduled(eq(DAY), eq(DAY), anyCollection(), isNull()))
                .thenReturn(List.of(assignment(88L, booking, ravi)));
        when(bookings.findUnassignedBetween(eq(DAY), eq(DAY), anyCollection(), anyCollection())).thenReturn(List.of());

        TechnicianScheduleResponseDTO result = service.getSchedule(DAY, DAY, null);

        ScheduledJobDTO job = result.technicians().get(0).jobs().get(0);
        assertEquals(LocalDateTime.of(DAY, LocalTime.of(11, 0)), job.start());
        assertEquals(LocalDateTime.of(DAY, LocalTime.of(12, 45)), job.end());
        assertEquals(105, job.durationMinutes());
        assertFalse(job.durationEstimated());
        assertFalse(job.timeUnknown());
        assertEquals(88L, job.assignmentId());
    }

    @Test
    void missingMinutesAndUnreadableTimeUseDefaults() {
        Booking booking = booking(51L, "after lunch");
        ServiceItem legacy = item(null);
        booking.setServiceItem(legacy);
        when(technicians.findAllActiveWithUser()).thenReturn(List.of());
        when(assignments.findScheduled(any(), any(), anyCollection(), isNull())).thenReturn(List.of());
        when(bookings.findUnassignedBetween(any(), any(), anyCollection(), anyCollection())).thenReturn(List.of(booking));

        ScheduledJobDTO job = service.getSchedule(DAY, DAY, null).unassigned().get(0);

        assertEquals(LocalDateTime.of(DAY, LocalTime.of(9, 0)), job.start());
        assertEquals(60, job.durationMinutes());
        assertTrue(job.durationEstimated());
        assertTrue(job.timeUnknown());
        assertNull(job.assignmentId());
    }

    @Test
    void rejectsBadRanges() {
        assertThrows(ResponseStatusException.class, () -> service.getSchedule(DAY, DAY.minusDays(1), null));
        assertThrows(ResponseStatusException.class, () -> service.getSchedule(DAY, DAY.plusDays(31), null));
    }

    // ---- planned vs actual times (rules by job state) ----
    private static final LocalDateTime PLAN_START = LocalDateTime.of(DAY, LocalTime.of(12, 0));
    private static final LocalDateTime PLAN_END = PLAN_START.plusMinutes(45);
    private static LocalDateTime at(int hour, int minute) { return LocalDateTime.of(DAY, LocalTime.of(hour, minute)); }
    private static TechnicianScheduleService.Times times(String status, LocalDateTime started, LocalDateTime completed, LocalDateTime now) {
        return TechnicianScheduleService.times(status, PLAN_START, PLAN_END, 45, started, completed, now);
    }

    @Test
    void notStartedJobUsesThePlan() {
        var t = times("assigned", null, null, at(11, 0));
        assertEquals("planned", t.source());
        assertEquals(PLAN_START, t.start());
        assertEquals(PLAN_END, t.end());
        assertFalse(t.notStarted());
    }

    @Test
    void pastJobThatNeverStartedIsFlagged() {
        var t = times("accepted", null, null, at(12, 16));
        assertEquals("planned", t.source());
        assertTrue(t.notStarted());
        assertFalse(times("assigned", null, null, at(12, 15)).notStarted()); // inside the 15 min grace
    }

    @Test
    void runningJobGrowsWithNowWhenLate() {
        var onTime = times("in_progress", at(12, 20), null, at(12, 40));
        assertEquals("running", onTime.source());
        assertEquals(at(12, 20), onTime.start());
        assertEquals(at(13, 5), onTime.end()); // started_at + 45
        assertFalse(onTime.runningLate());

        var late = times("paused", at(12, 20), null, at(13, 30));
        assertEquals(at(13, 30), late.end()); // now
        assertTrue(late.runningLate());
    }

    @Test
    void completedJobUsesRecordedTimes() {
        var t = times("completed", at(12, 20), at(13, 30), at(15, 0));
        assertEquals("actual", t.source());
        assertEquals(at(12, 20), t.start());
        assertEquals(at(13, 30), t.end());
    }

    @Test
    void completedInOneTapFallsBackToThePlan() {
        var t = times("completed", at(14, 0), at(14, 0), at(15, 0));
        assertEquals("not_recorded", t.source());
        assertEquals(PLAN_START, t.start());
        assertEquals(PLAN_END, t.end());
        assertEquals("not_recorded", times("in_progress", null, null, at(12, 30)).source());
    }

    @Test
    void recordedTimesAreConvertedToWorkshopZoneAndBadOnesIgnored() {
        TechnicianProfile ravi = technician(7L, "Ravi");
        Booking booking = booking(60L, "12:00 PM");
        booking.getServiceSelections().add(selection(booking, item(45)));
        BookingAssignment done = assignment(90L, booking, ravi);
        done.setStatus("completed");
        // 06:50 UTC = 12:20 IST, 08:00 UTC = 13:30 IST
        done.setStartedAt(OffsetDateTime.of(2026, 12, 3, 6, 50, 0, 0, ZoneOffset.UTC));
        done.setCompletedAt(OffsetDateTime.of(2026, 12, 3, 8, 0, 0, 0, ZoneOffset.UTC));
        service.zone = ZoneId.of("Asia/Kolkata");
        service.clock = Clock.fixed(at(16, 0).atZone(service.zone).toInstant(), service.zone);
        when(technicians.findAllActiveWithUser()).thenReturn(List.of(ravi));
        when(assignments.findScheduled(any(), any(), anyCollection(), isNull())).thenReturn(List.of(done));
        when(bookings.findUnassignedBetween(any(), any(), anyCollection(), anyCollection())).thenReturn(List.of());

        ScheduledJobDTO job = service.getSchedule(DAY, DAY, null).technicians().get(0).jobs().get(0);
        assertEquals("actual", job.timeSource());
        assertEquals(at(12, 20), job.start());
        assertEquals(at(13, 30), job.end());
        assertEquals(70, job.durationMinutes());
        assertEquals(45, job.plannedMinutes());
        assertEquals(PLAN_START, job.plannedStart());

        // A completed time in the future (wrong phone clock) is not trusted.
        done.setCompletedAt(OffsetDateTime.of(2026, 12, 3, 20, 0, 0, 0, ZoneOffset.UTC));
        ScheduledJobDTO again = service.getSchedule(DAY, DAY, null).technicians().get(0).jobs().get(0);
        assertEquals("not_recorded", again.timeSource());
        assertEquals(PLAN_START, again.start());
    }

    private static TechnicianProfile technician(Long id, String name) {
        User user = new User(); user.setId(id + 100); user.setFirstName(name); user.setLastName("Teja");
        TechnicianProfile profile = new TechnicianProfile(); profile.setId(id); profile.setUser(user);
        profile.setEmployeeCode("T" + id);
        return profile;
    }

    private static Booking booking(Long id, String time) {
        Booking booking = new Booking(); booking.setId(id); booking.setBookingReference("BK-" + id);
        booking.setPreferredDate(DAY); booking.setPreferredTime(time); booking.setStatus("confirmed");
        return booking;
    }

    private static ServiceItem item(Integer minutes) {
        ServiceItem item = new ServiceItem(); item.setName("Service " + minutes); item.setEstimatedDurationMinutes(minutes);
        return item;
    }

    private static BookingServiceSelection selection(Booking booking, ServiceItem item) {
        BookingServiceSelection selection = new BookingServiceSelection();
        selection.setBooking(booking); selection.setServiceItem(item); selection.setPrice(BigDecimal.TEN);
        return selection;
    }

    private static BookingAssignment assignment(Long id, Booking booking, TechnicianProfile technician) {
        BookingAssignment assignment = new BookingAssignment(); assignment.setId(id);
        assignment.setBooking(booking); assignment.setTechnicianProfile(technician); assignment.setStatus("assigned");
        return assignment;
    }
}
