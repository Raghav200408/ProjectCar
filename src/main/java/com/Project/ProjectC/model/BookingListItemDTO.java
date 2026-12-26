package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.BookingAssignment;
import com.Project.ProjectC.entity.User;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.Getter;

/** A booking with the related records a bookings list shows, so a page needs one request. */
@Getter
public class BookingListItemDTO extends BookingResponseDTO {
    private final CustomerSummary customer;
    private final VehicleResponseDTO vehicle;
    private final String serviceName;
    private final List<TechnicianAssignment> assignments;

    public BookingListItemDTO(Booking booking, List<BookingAssignment> bookingAssignments) {
        super(booking);
        customer = new CustomerSummary(booking.getCustomer());
        // The picture can be megabytes. The booking details endpoint returns it.
        vehicle = new VehicleResponseDTO(booking.getVehicle(), false);
        serviceName = booking.getServiceDisplayName();
        assignments = bookingAssignments.stream().map(TechnicianAssignment::new).toList();
    }

    public record CustomerSummary(Long id, String firstName, String lastName, String phone) {
        CustomerSummary(User user) {
            this(user.getId(), user.getFirstName(), user.getLastName(), user.getPhone());
        }
    }

    public record TechnicianAssignment(
            Long technicianProfileId, Long technicianUserId, String name, String status) {
        TechnicianAssignment(BookingAssignment assignment) {
            this(
                    assignment.getTechnicianProfile().getId(),
                    assignment.getTechnicianProfile().getUser().getId(),
                    displayName(assignment),
                    assignment.getStatus());
        }

        private static String displayName(BookingAssignment assignment) {
            User user = assignment.getTechnicianProfile().getUser();
            String name =
                    Stream.of(user.getFirstName(), user.getLastName())
                            .filter(Objects::nonNull)
                            .filter(part -> !part.isBlank())
                            .collect(Collectors.joining(" "));
            return name.isEmpty() ? assignment.getTechnicianProfile().getEmployeeCode() : name;
        }
    }
}
