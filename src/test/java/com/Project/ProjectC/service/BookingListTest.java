package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.*;
import com.Project.ProjectC.model.BookingListItemDTO;
import com.Project.ProjectC.repository.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

@ExtendWith(MockitoExtension.class)
class BookingListTest {
    @Mock BookingRepository bookings;
    @Mock BookingAssignmentRepository assignments;
    @Mock BookingPartService bookingPartService;
    @InjectMocks BookingService service;

    @Test
    void returnsRelatedRecordsWithoutTheVehiclePicture() {
        Booking first = booking(1L);
        Booking second = booking(2L);
        when(bookings.search(any(), any(), any(), any(), any(), any(), eq("asha"), any()))
                .thenReturn(new PageImpl<>(List.of(first, second)));
        when(assignments.findByBooking_IdInAndStatusNotInOrderByIdAsc(
                        List.of(1L, 2L), List.of("cancelled", "rejected")))
                .thenReturn(List.of(assignment(first, "Ravi", "K"), assignment(first, null, " ")));

        Page<BookingListItemDTO> result =
                service.listBookings(null, null, null, null, null, null, " asha ", 0, 20);

        BookingListItemDTO row = result.getContent().get(0);
        assertEquals("Asha", row.getCustomer().firstName());
        assertEquals("999", row.getCustomer().phone());
        assertEquals("Honda", row.getVehicle().getMake());
        assertNull(row.getVehicle().getImageBase64());
        assertEquals("Oil change", row.getServiceName());
        assertEquals(
                List.of("Ravi K", "EMP-1"),
                row.getAssignments().stream()
                        .map(BookingListItemDTO.TechnicianAssignment::name)
                        .toList());
        assertTrue(result.getContent().get(1).getAssignments().isEmpty());
        verify(bookings).findDetailedByIdIn(List.of(1L, 2L));
        verify(bookingPartService).reconcileArrivalStatus(first);
    }

    @Test
    void blankSearchIsNoSearchAndEmptyPageLoadsNothingMore() {
        when(bookings.search(any(), any(), any(), any(), any(), any(), isNull(), any()))
                .thenReturn(Page.empty());
        assertTrue(service.listBookings(null, null, null, null, null, null, "  ", 0, 20).isEmpty());
        verify(bookings, never()).findDetailedByIdIn(any());
        verifyNoInteractions(assignments);
    }

    private static Booking booking(Long id) {
        User customer = new User();
        customer.setId(5L);
        customer.setFirstName("Asha");
        customer.setPhone("999");
        Vehicle vehicle = new Vehicle();
        vehicle.setCustomer(customer);
        vehicle.setMake("Honda");
        vehicle.setImageBase64("data:image/png;base64,AAAA");
        ServiceItem item = new ServiceItem();
        item.setName("Oil change");
        Booking booking = new Booking();
        booking.setId(id);
        booking.setCustomer(customer);
        booking.setVehicle(vehicle);
        booking.setServiceItem(item);
        return booking;
    }

    private static BookingAssignment assignment(Booking booking, String first, String last) {
        User user = new User();
        user.setId(8L);
        user.setFirstName(first);
        user.setLastName(last);
        TechnicianProfile profile = new TechnicianProfile();
        profile.setId(3L);
        profile.setUser(user);
        profile.setEmployeeCode("EMP-1");
        BookingAssignment assignment = new BookingAssignment();
        assignment.setBooking(booking);
        assignment.setTechnicianProfile(profile);
        return assignment;
    }
}
