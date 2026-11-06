package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.BookingAssignment;

import java.time.LocalDate;

public record JobHistoryResponseDTO(
        String id,
        String vehicle,
        String service,
        LocalDate date,
        String status
) {
    public JobHistoryResponseDTO(BookingAssignment assignment) {
        this(
                assignment.getBooking().getBookingReference(),
                assignment.getBooking().getVehicle().getMake() + " " + assignment.getBooking().getVehicle().getModel(),
                assignment.getBooking().getServiceItem() != null
                        ? assignment.getBooking().getServiceItem().getName()
                        : assignment.getBooking().getServiceCatalog() != null
                                ? assignment.getBooking().getServiceCatalog().getName()
                                : "Service unavailable",
                assignment.getAssignedAt().toLocalDate(),
                assignment.getStatus());
    }
}
