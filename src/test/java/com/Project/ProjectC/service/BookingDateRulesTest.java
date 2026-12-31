package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.WorkshopHoliday;
import com.Project.ProjectC.repository.WorkshopHolidayRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BookingDateRulesTest {
    @Mock WorkshopHolidayRepository holidays;
    @InjectMocks BookingDateRules rules;

    // Thursday 03 Dec 2026, 00:30 in India = Wednesday 02 Dec 19:00 UTC.
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 3);

    @BeforeEach
    void fixedClock() {
        rules.zone = IST;
        rules.clock = Clock.fixed(ZonedDateTime.of(TODAY.atTime(0, 30), IST).toInstant(), IST);
    }

    @Test
    void todayUsesTheWorkshopZoneNotUtc() {
        assertEquals(TODAY, rules.today());
    }

    @Test
    void sundayIsClosedForEveryone() {
        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> rules.checkOpen(LocalDate.of(2026, 12, 6)));
        assertTrue(error.getReason().contains("Sundays"));
        verifyNoInteractions(holidays);
    }

    @Test
    void holidayIsClosedAndNamed() {
        WorkshopHoliday christmas = new WorkshopHoliday();
        christmas.setName("Christmas");
        when(holidays.findByHolidayDate(LocalDate.of(2026, 12, 25)))
                .thenReturn(Optional.of(christmas));
        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> rules.checkOpen(LocalDate.of(2026, 12, 25)));
        assertTrue(error.getReason().contains("Christmas"));
    }

    @Test
    void normalWeekdayIsOpen() {
        when(holidays.findByHolidayDate(any())).thenReturn(Optional.empty());
        assertDoesNotThrow(() -> rules.checkOpen(LocalDate.of(2026, 12, 7)));
    }

    @Test
    void customerWindowIsTodayToTodayPlus30() {
        assertDoesNotThrow(() -> rules.checkCustomerWindow(TODAY));
        assertDoesNotThrow(() -> rules.checkCustomerWindow(TODAY.plusDays(30)));
        assertThrows(
                ResponseStatusException.class, () -> rules.checkCustomerWindow(TODAY.plusDays(31)));
        assertThrows(
                ResponseStatusException.class, () -> rules.checkCustomerWindow(TODAY.minusDays(1)));
    }

    @Test
    void managerCannotChoosePastDate() {
        assertThrows(ResponseStatusException.class, () -> rules.checkNotPast(TODAY.minusDays(1)));
        assertDoesNotThrow(() -> rules.checkNotPast(TODAY));
    }

    @Test
    void elapsedPreferredTimeIsRejected() {
        rules.clock = Clock.fixed(ZonedDateTime.of(TODAY.atTime(13, 0), IST).toInstant(), IST);
        assertThrows(
                ResponseStatusException.class, () -> rules.checkPreferredTime(TODAY, "morning"));
        assertThrows(
                ResponseStatusException.class, () -> rules.checkPreferredTime(TODAY, "afternoon"));
        assertDoesNotThrow(() -> rules.checkPreferredTime(TODAY, "evening"));
        assertDoesNotThrow(() -> rules.checkPreferredTime(TODAY.plusDays(1), "morning"));
    }
}
