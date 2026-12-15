package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.Invoice;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.entity.Vehicle;
import com.Project.ProjectC.repository.BookingPartRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.InvoiceRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {
    @Mock InvoiceRepository invoices;
    @Mock BookingRepository bookings;
    @Mock BookingPartRepository parts;
    @InjectMocks InvoiceService service;

    @Test
    void createsSecondInvoiceForSameBookingWithSeparateNumberAndLines() {
        User customer = new User();
        customer.setFirstName("Customer");
        Vehicle vehicle = new Vehicle();
        vehicle.setMake("Toyota");
        vehicle.setModel("Innova");
        Booking booking = new Booking();
        booking.setId(7L);
        booking.setBookingReference("BK-7");
        booking.setCustomer(customer);
        booking.setVehicle(vehicle);
        Invoice first = new Invoice();
        first.setBooking(booking);
        first.setInvoiceNumber("INV-BK-7");
        first.setStatus("final");
        when(bookings.findForUpdate(7L)).thenReturn(Optional.of(booking));
        when(invoices.findByBooking_IdOrderByIdAsc(7L)).thenReturn(List.of(first));
        when(invoices.saveAndFlush(any(Invoice.class))).thenAnswer(call -> call.getArgument(0));

        var second = service.newDraft(7L);
        assertEquals("INV-BK-7-2", second.invoiceNumber());
        assertEquals("draft", second.status());
        assertEquals("Additional service", ((Map<?, ?>) ((List<?>) second.document().get("lines")).get(0)).get("description"));
        assertEquals("INV-BK-7", first.getInvoiceNumber());
    }

    @Test
    void savesTotalsFromLinesAndRejectsDiscountAboveLineAmount() {
        Booking booking = new Booking();
        booking.setId(7L);
        Invoice invoice = new Invoice();
        invoice.setId(3L);
        invoice.setBooking(booking);
        invoice.setInvoiceNumber("INV-7");
        when(invoices.findLockedById(3L)).thenReturn(Optional.of(invoice));
        when(invoices.saveAndFlush(any(Invoice.class))).thenAnswer(call -> call.getArgument(0));

        Map<String, Object> valid = Map.of("lines", List.of(Map.of(
                "description", "Labour", "qty", "2", "rate", "100", "discount", "10")),
                "cgst", 9, "sgst", 9);
        var saved = service.saveDraft(3L, valid);
        assertEquals(new BigDecimal("190.00"), saved.subtotal());
        assertEquals(new BigDecimal("17.10"), saved.cgstAmount());
        assertEquals(new BigDecimal("224.20"), saved.grandTotal());

        Map<String, Object> invalid = Map.of("lines", List.of(Map.of(
                "description", "Labour", "qty", 1, "rate", 100, "discount", 101)));
        assertThrows(ResponseStatusException.class, () -> service.saveDraft(3L, invalid));
    }
}
