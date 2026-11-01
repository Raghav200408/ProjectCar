package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.RescheduleBookingRequestDTO;
import com.Project.ProjectC.repository.*;
import java.time.OffsetDateTime;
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
    @InjectMocks BookingService service;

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
        OffsetDateTime previous = OffsetDateTime.now().plusDays(1);
        booking.setScheduledAt(previous);
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(bookings.saveAndFlush(booking)).thenReturn(booking);
        RescheduleBookingRequestDTO request = request();
        service.rescheduleBooking(1L, request);
        assertEquals("assigned", booking.getStatus());
        assertEquals(previous, booking.getPreviousScheduledAt());
        assertEquals(request.getScheduledAt(), booking.getScheduledAt());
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
