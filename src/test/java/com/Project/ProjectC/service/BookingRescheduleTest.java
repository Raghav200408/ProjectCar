package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.RescheduleBookingRequestDTO;
import com.Project.ProjectC.repository.*;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BookingRescheduleTest {
    @Mock BookingRepository bookings;
    @Mock UserRepository users;
    @Mock VehicleRepository vehicles;
    @Mock ServiceCatalogRepository catalogs;
    @Mock ServiceItemRepository services;
    @Mock BookingDateRules dateRules;
    @InjectMocks BookingService service;

    @org.junit.jupiter.api.BeforeEach
    void workshopZone() {
        lenient().when(dateRules.zone()).thenReturn(ZoneId.of("Asia/Kolkata"));
    }

    @Test void refusesClosedDay() {
        Booking booking = new Booking();
        booking.setStatus("confirmed");
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        doThrow(new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "closed"))
                .when(dateRules).checkOpen(any());
        assertThrows(ResponseStatusException.class, () -> service.rescheduleBooking(1L, request()));
        verify(bookings, never()).saveAndFlush(any());
    }

    private RescheduleBookingRequestDTO request() {
        RescheduleBookingRequestDTO request = new RescheduleBookingRequestDTO();
        request.setScheduledAt(OffsetDateTime.now().plusDays(3));
        request.setReason(" Customer requested a later appointment ");
        return request;
    }

    @Test void preservesAssignedStatusAndRecordsPreviousAppointment() {
        Booking booking = new Booking();
        booking.setCustomer(new User());
        booking.setVehicle(new Vehicle());
        booking.setStatus("assigned");
        java.time.LocalDate previousDate = java.time.LocalDate.now(ZoneId.of("Asia/Kolkata")).plusDays(1);
        booking.setPreferredDate(previousDate);
        booking.setPreferredTime("09:00 AM");
        OffsetDateTime previous = previousDate.atTime(9, 0).atZone(ZoneId.of("Asia/Kolkata")).toOffsetDateTime();
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(bookings.saveAndFlush(booking)).thenReturn(booking);
        RescheduleBookingRequestDTO request = request();
        service.rescheduleBooking(1L, request);
        assertEquals("assigned", booking.getStatus());
        assertEquals(previous, booking.getPreviousScheduledAt());
        assertEquals(request.getScheduledAt().toLocalDate(), booking.getPreferredDate());
        assertEquals(request.getScheduledAt().format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)), booking.getPreferredTime());
        assertNotNull(booking.getRescheduledAt());
        assertEquals(request.getReason().trim(), booking.getRescheduleReason());
    }

    @Test void rejectsCompletedBooking() {
        Booking booking = new Booking();
        booking.setStatus("completed");
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        assertThrows(ResponseStatusException.class, () -> service.rescheduleBooking(1L, request()));
        verify(bookings, never()).saveAndFlush(any());
    }

    @Test void rejectsPastAppointment() {
        Booking booking = new Booking();
        booking.setStatus("confirmed");
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        RescheduleBookingRequestDTO request = request();
        request.setScheduledAt(OffsetDateTime.now().minusDays(1));
        assertThrows(ResponseStatusException.class, () -> service.rescheduleBooking(1L, request));
        verify(bookings, never()).saveAndFlush(any());
    }
}
