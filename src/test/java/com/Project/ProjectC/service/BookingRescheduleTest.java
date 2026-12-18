package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.RescheduleBookingRequestDTO;
import com.Project.ProjectC.repository.*;
import com.Project.ProjectC.security.service.CustomUserDetails;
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
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@ExtendWith(MockitoExtension.class)
class BookingRescheduleTest {
    @Mock BookingRepository bookings;
    @Mock UserRepository users;
    @Mock VehicleRepository vehicles;
    @Mock ServiceCatalogRepository catalogs;
    @Mock ServiceItemRepository services;
    @Mock BookingDateRules dateRules;
    @InjectMocks BookingService service;
    @Mock CustomUserDetails manager;

    @org.junit.jupiter.api.BeforeEach
    void workshopZone() {
        lenient().when(dateRules.zone()).thenReturn(ZoneId.of("Asia/Kolkata"));
        lenient().when(manager.getAuthorities()).thenReturn((java.util.Collection) java.util.List.of(new SimpleGrantedAuthority("ROLE_MANAGER")));
    }

    @Test void refusesClosedDay() {
        Booking booking = new Booking();
        booking.setStatus("confirmed");
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        doThrow(new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "closed"))
                .when(dateRules).checkOpen(any());
        assertThrows(ResponseStatusException.class, () -> service.rescheduleBooking(1L, request(), manager));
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
        ServiceItem selectedService = new ServiceItem();
        selectedService.setId(42L);
        booking.setServiceItem(selectedService);
        booking.setStatus("assigned");
        java.time.LocalDate previousDate = java.time.LocalDate.now(ZoneId.of("Asia/Kolkata")).plusDays(1);
        booking.setPreferredDate(previousDate);
        booking.setPreferredTime("09:00 AM");
        OffsetDateTime previous = previousDate.atTime(9, 0).atZone(ZoneId.of("Asia/Kolkata")).toOffsetDateTime();
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(bookings.saveAndFlush(booking)).thenReturn(booking);
        RescheduleBookingRequestDTO request = request();
        service.rescheduleBooking(1L, request, manager);
        assertEquals("assigned", booking.getStatus());
        assertSame(selectedService, booking.getServiceItem());
        assertEquals(previous, booking.getPreviousScheduledAt());
        OffsetDateTime workshopTime = request.getScheduledAt().atZoneSameInstant(ZoneId.of("Asia/Kolkata")).toOffsetDateTime();
        assertEquals(workshopTime.toLocalDate(), booking.getPreferredDate());
        assertEquals(workshopTime.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)), booking.getPreferredTime());
        assertNotNull(booking.getRescheduledAt());
        assertEquals(request.getReason().trim(), booking.getRescheduleReason());
    }

    @Test void rejectsCompletedBooking() {
        Booking booking = new Booking();
        booking.setStatus("completed");
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        assertThrows(ResponseStatusException.class, () -> service.rescheduleBooking(1L, request(), manager));
        verify(bookings, never()).saveAndFlush(any());
    }

    @Test void rejectsPastAppointment() {
        Booking booking = new Booking();
        booking.setStatus("confirmed");
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        RescheduleBookingRequestDTO request = request();
        request.setScheduledAt(OffsetDateTime.now().minusDays(1));
        assertThrows(ResponseStatusException.class, () -> service.rescheduleBooking(1L, request, manager));
        verify(bookings, never()).saveAndFlush(any());
    }

    @Test void customerCanRescheduleOwnBooking() {
        Booking booking = new Booking();
        User customer = new User();
        customer.setId(5L);
        booking.setCustomer(customer);
        booking.setVehicle(new Vehicle());
        booking.setStatus("confirmed");
        booking.setPreferredDate(java.time.LocalDate.now(ZoneId.of("Asia/Kolkata")).plusDays(1));
        booking.setPreferredTime("09:00 AM");
        CustomUserDetails principal = mock(CustomUserDetails.class);
        when(principal.getUserId()).thenReturn(5L);
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(bookings.saveAndFlush(booking)).thenReturn(booking);
        service.rescheduleBooking(1L, request(), principal);
        verify(bookings).saveAndFlush(booking);
    }

    @Test void customerCannotRescheduleAnotherCustomersBooking() {
        Booking booking = new Booking();
        User customer = new User();
        customer.setId(5L);
        booking.setCustomer(customer);
        CustomUserDetails principal = mock(CustomUserDetails.class);
        when(principal.getUserId()).thenReturn(6L);
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        assertThrows(ResponseStatusException.class, () -> service.rescheduleBooking(1L, request(), principal));
        verify(bookings, never()).saveAndFlush(any());
    }
}
