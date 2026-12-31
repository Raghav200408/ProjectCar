package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.security.service.CustomUserDetails;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BookingReadyForPickupTest {
    @Mock BookingRepository bookings;
    @Mock NotificationService notifications;
    @Mock CustomUserDetails principal;
    @InjectMocks BookingService service;

    @Test
    void managerCanMarkCompletedBookingReadyWithoutClearingCompletionTime() {
        Booking booking = new Booking();
        booking.setStatus("completed");
        OffsetDateTime completedAt = OffsetDateTime.now().minusHours(1);
        booking.setCompletedAt(completedAt);
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(principal.getAuthorities())
                .thenReturn(List.of(new SimpleGrantedAuthority("ROLE_MANAGER")));

        service.updateStatus(1L, "ready_for_pickup", principal);

        assertEquals("ready_for_pickup", booking.getStatus());
        assertEquals(completedAt, booking.getCompletedAt());
        verify(bookings).save(booking);
    }

    @Test
    void unfinishedBookingCannotBeMarkedReady() {
        Booking booking = new Booking();
        booking.setStatus("in_progress");
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(principal.getAuthorities())
                .thenReturn(List.of(new SimpleGrantedAuthority("ROLE_MANAGER")));

        assertThrows(
                ResponseStatusException.class,
                () -> service.updateStatus(1L, "ready_for_pickup", principal));
        verify(bookings, never()).save(any());
    }

    @Test
    void technicianCannotMarkBookingReady() {
        Booking booking = new Booking();
        booking.setStatus("completed");
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(principal.getAuthorities())
                .thenReturn(List.of(new SimpleGrantedAuthority("ROLE_TECHNICIAN")));

        assertThrows(
                ResponseStatusException.class,
                () -> service.updateStatus(1L, "ready_for_pickup", principal));
        verify(bookings, never()).save(any());
    }

    @Test
    void customerMustContactManagerToCancelAfterTechnicianAssignment() {
        Booking booking = new Booking();
        User customer = new User();
        customer.setId(7L);
        booking.setCustomer(customer);
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(principal.getAuthorities())
                .thenReturn(List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
        when(principal.getUserId()).thenReturn(7L);

        for (String status :
                List.of(
                        "assigned",
                        "in_progress",
                        "paused",
                        "waiting_for_parts",
                        "all_parts_arrived")) {
            booking.setStatus(status);
            ResponseStatusException error =
                    assertThrows(
                            ResponseStatusException.class,
                            () ->
                                    service.updateStatus(
                                            1L, "cancelled", "Changed plans", principal));
            assertTrue(error.getReason().contains("Contact the manager"));
        }
        verify(bookings, never()).save(any());
    }

    @Test
    void managerCanCancelServiceInProgress() {
        Booking booking = new Booking();
        booking.setStatus("in_progress");
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(principal.getAuthorities())
                .thenReturn(List.of(new SimpleGrantedAuthority("ROLE_MANAGER")));

        service.updateStatus(1L, "cancelled", "Customer requested cancellation", principal);

        assertEquals("cancelled", booking.getStatus());
        assertEquals("Manager", booking.getCancelledBy());
        verify(bookings).save(booking);
    }
}
