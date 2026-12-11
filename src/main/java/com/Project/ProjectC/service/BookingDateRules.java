package com.Project.ProjectC.service;

import com.Project.ProjectC.repository.WorkshopHolidayRepository;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Which dates can be booked.
 * Everyone: not a Sunday, not a workshop holiday.
 * Customers only: from today up to today + {@value #CUSTOMER_WINDOW_DAYS} days.
 */
@Component
@RequiredArgsConstructor
public class BookingDateRules {
    public static final int CUSTOMER_WINDOW_DAYS = 30;
    private static final DateTimeFormatter SHOW = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH);

    private final WorkshopHolidayRepository holidays;

    @Value("${app.workshop-zone:Asia/Kolkata}")
    ZoneId zone = ZoneId.of("Asia/Kolkata");

    /** Replaced in tests. */
    Clock clock = Clock.systemUTC();

    public ZoneId zone() {
        return zone;
    }

    public LocalDate today() {
        return LocalDate.ofInstant(clock.instant(), zone);
    }

    /** Refuses Sundays and holidays (400). */
    public void checkOpen(LocalDate date) {
        if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw badRequest("The workshop is closed on Sundays. Select another date.");
        }
        holidays.findByHolidayDate(date).ifPresent(holiday -> {
            throw badRequest("The workshop is closed on " + date.format(SHOW) + " (" + holiday.getName()
                    + "). Select another date.");
        });
    }

    /** Refuses dates before today or more than 30 days ahead (400). */
    public void checkCustomerWindow(LocalDate date) {
        LocalDate today = today();
        if (date.isBefore(today)) {
            throw badRequest("Select today or a later date.");
        }
        LocalDate last = today.plusDays(CUSTOMER_WINDOW_DAYS);
        if (date.isAfter(last)) {
            throw badRequest("You can book up to " + CUSTOMER_WINDOW_DAYS + " days ahead (until "
                    + last.format(SHOW) + ").");
        }
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
