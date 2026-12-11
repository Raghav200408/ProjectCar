package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.HolidayCreatedResponseDTO;
import com.Project.ProjectC.model.HolidayRequestDTO;
import com.Project.ProjectC.model.HolidayResponseDTO;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.WorkshopHolidayRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class HolidayServiceTest {
    @Mock WorkshopHolidayRepository holidays;
    @Mock BookingRepository bookings;
    @Mock BookingDateRules dateRules;
    @InjectMocks HolidayService service;

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 3);
    private static final LocalDate DIWALI = LocalDate.of(2026, 12, 10);

    @BeforeEach
    void today() {
        lenient().when(dateRules.today()).thenReturn(TODAY);
    }

    @Test
    void createSavesAndReturnsAffectedBookings() {
        when(holidays.existsByHolidayDate(DIWALI)).thenReturn(false);
        when(holidays.saveAndFlush(any())).thenAnswer(call -> {
            WorkshopHoliday saved = call.getArgument(0);
            saved.setId(5L);
            return saved;
        });
        Booking booking = new Booking();
        booking.setId(50L);
        booking.setBookingReference("BK-50");
        booking.setPreferredTime("10:00 AM");
        booking.setStatus("confirmed");
        User customer = new User(); customer.setFirstName("Suresh"); customer.setLastName("Varma");
        booking.setCustomer(customer);
        when(bookings.findOpenOnDate(eq(DIWALI), anyCollection())).thenReturn(List.of(booking));

        HolidayCreatedResponseDTO result = service.create(new HolidayRequestDTO(DIWALI, "  Diwali "));

        assertEquals("Diwali", result.holiday().name());
        assertEquals(1, result.holiday().affectedBookings());
        assertEquals("Suresh Varma", result.affectedBookings().get(0).customerName());
    }

    @Test
    void duplicateDateIsConflict() {
        when(holidays.existsByHolidayDate(DIWALI)).thenReturn(true);
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.create(new HolidayRequestDTO(DIWALI, "Diwali")));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(holidays, never()).saveAndFlush(any());
    }

    @Test
    void pastDateIsRefused() {
        assertThrows(ResponseStatusException.class,
                () -> service.create(new HolidayRequestDTO(TODAY.minusDays(1), "Old")));
        verify(holidays, never()).saveAndFlush(any());
    }

    @Test
    void listAddsOpenBookingCounts() {
        WorkshopHoliday holiday = new WorkshopHoliday();
        holiday.setId(5L); holiday.setHolidayDate(DIWALI); holiday.setName("Diwali");
        when(holidays.findByHolidayDateBetweenOrderByHolidayDateAsc(TODAY, TODAY.plusDays(365)))
                .thenReturn(List.of(holiday));
        when(bookings.countOpenByDates(anyCollection(), anyCollection()))
                .thenReturn(List.<Object[]>of(new Object[] {DIWALI, 3L}));

        List<HolidayResponseDTO> result = service.list(null, null);

        assertEquals(3, result.get(0).affectedBookings());
    }
}
