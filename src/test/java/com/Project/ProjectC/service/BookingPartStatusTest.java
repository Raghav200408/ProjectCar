package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.BookingPart;
import com.Project.ProjectC.repository.BookingPartRepository;
import com.Project.ProjectC.repository.BookingRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingPartStatusTest {
    @Mock BookingPartRepository parts;
    @Mock BookingRepository bookings;
    @Mock NotificationService notifications;
    @InjectMocks BookingPartService service;

    private BookingPart part(Long id, Booking booking, String status) {
        BookingPart part = new BookingPart();
        part.setId(id);
        part.setBooking(booking);
        part.setName("Part " + id);
        part.setQuantity(1);
        part.setUnitPrice(BigDecimal.ONE);
        part.setStatus(status);
        part.setCustomerApproval("approved");
        return part;
    }

    @Test void managerCannotOrderPartBeforeCustomerApproval() {
        Booking booking = new Booking();
        booking.setId(1L);
        BookingPart quoted = part(10L, booking, "requested");
        quoted.setCustomerApproval("pending");
        when(parts.findById(10L)).thenReturn(Optional.of(quoted));
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));

        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> service.updateStatus(10L, "ordered"));
        assertEquals("requested", quoted.getStatus());
    }

    @Test void lastArrivalMakesBookingReadyForAssignment() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setStatus("waiting_for_parts");
        BookingPart first = part(10L, booking, "arrived");
        BookingPart last = part(11L, booking, "ordered");
        when(parts.findById(11L)).thenReturn(Optional.of(last));
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(parts.saveAndFlush(last)).thenReturn(last);
        when(parts.findByBooking_IdOrderByCreatedAtAsc(1L)).thenReturn(List.of(first, last));

        service.updateStatus(11L, "arrived");

        assertEquals("all_parts_arrived", booking.getStatus());
    }

    @Test void orderingPartAgainReturnsBookingToWaiting() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setStatus("all_parts_arrived");
        BookingPart first = part(10L, booking, "arrived");
        BookingPart last = part(11L, booking, "arrived");
        when(parts.findById(11L)).thenReturn(Optional.of(last));
        when(bookings.findForUpdate(1L)).thenReturn(Optional.of(booking));
        when(parts.saveAndFlush(last)).thenReturn(last);
        when(parts.findByBooking_IdOrderByCreatedAtAsc(1L)).thenReturn(List.of(first, last));

        service.updateStatus(11L, "ordered");

        assertEquals("waiting_for_parts", booking.getStatus());
    }

    @Test void refreshRepairsWaitingBookingWhosePartsAlreadyArrived() {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setStatus("waiting_for_parts");
        when(parts.findByBooking_IdOrderByCreatedAtAsc(1L)).thenReturn(List.of(
                part(10L, booking, "arrived"), part(11L, booking, "installed")));

        service.reconcileArrivalStatus(booking);

        assertEquals("all_parts_arrived", booking.getStatus());
    }
}
