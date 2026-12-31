package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.Role;
import com.Project.ProjectC.entity.ServiceCatalog;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.entity.Vehicle;
import com.Project.ProjectC.model.BookingRequestDTO;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.ServiceCatalogRepository;
import com.Project.ProjectC.repository.UserRepository;
import com.Project.ProjectC.repository.VehicleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookingCreationNotificationTest {
    @Mock BookingRepository bookings;
    @Mock UserRepository users;
    @Mock VehicleRepository vehicles;
    @Mock ServiceCatalogRepository catalogs;
    @Mock BookingDateRules dateRules;
    @Mock NotificationService notifications;
    @InjectMocks BookingService service;

    @Test
    void customerReceivesBellNotificationWhenBookingIsCreated() {
        Role role = new Role();
        role.setName("customer");
        User customer = new User();
        customer.setId(1L);
        customer.setRole(role);
        customer.setPhone("9876543210");

        Vehicle vehicle = new Vehicle();
        vehicle.setId(2L);
        vehicle.setCustomer(customer);
        vehicle.setStatus("active");

        ServiceCatalog catalog = new ServiceCatalog();
        catalog.setId(3L);
        catalog.setPackagePrice(BigDecimal.TEN);

        BookingRequestDTO request = new BookingRequestDTO();
        request.setCustomerId(1L);
        request.setVehicleId(2L);
        request.setServiceCatalogId(3L);
        request.setPreferredDate(LocalDate.now().plusDays(1));
        request.setPreferredTime("morning");
        request.setPreferredContactMethod("phone");
        request.setServiceAddress("Workshop Road");
        request.setAddressDetails("12");
        request.setStatus("requested");

        when(users.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(customer));
        when(vehicles.findByIdAndDeletedAtIsNull(2L)).thenReturn(Optional.of(vehicle));
        when(catalogs.findByIdAndDeletedAtIsNull(3L)).thenReturn(Optional.of(catalog));
        when(bookings.saveAndFlush(any(Booking.class))).thenAnswer(call -> call.getArgument(0));

        var result = service.createBookings(request, true);

        assertEquals(1, result.size());
        verify(notifications)
                .notifyUser(
                        eq(customer),
                        any(Booking.class),
                        eq("booking_request_received"),
                        eq("Booking request received"),
                        eq(
                                "Your booking "
                                        + result.get(0).getBookingReference()
                                        + " has been received. We will confirm it after review."));
        verify(notifications)
                .notifyManagers(
                        any(Booking.class),
                        eq("booking_requested"),
                        eq("New booking to review"),
                        eq(
                                "Review and confirm booking "
                                        + result.get(0).getBookingReference()
                                        + "."));
    }
}
