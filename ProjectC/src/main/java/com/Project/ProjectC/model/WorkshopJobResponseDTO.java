package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.*;
import lombok.Getter;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
public class WorkshopJobResponseDTO {
    private final Long id, bookingId, version;
    private final String reference, bookingReference, stage, status, customerName, vehicleName,
            registrationNumber, serviceName;
    private final OffsetDateTime checkedInAt, stageEnteredAt, promisedAt;
    private final List<Technician> technicians;
    public record Technician(Long profileId, Long userId, String name) {}

    public WorkshopJobResponseDTO(WorkshopJob job, List<BookingAssignment> assignments) {
        Booking booking = job.getBooking();
        id = job.getId(); bookingId = booking.getId(); version = job.getVersion();
        reference = job.getReference(); bookingReference = booking.getBookingReference();
        stage = job.getStage(); status = job.getStatus();
        User customer = booking.getCustomer();
        customerName = fullName(customer);
        vehicleName = booking.getVehicle().getMake() + " " + booking.getVehicle().getModel();
        registrationNumber = booking.getVehicle().getRegistrationNumber();
        serviceName = booking.getServiceCatalog() != null ? booking.getServiceCatalog().getName()
                : booking.getServiceItem() != null ? booking.getServiceItem().getName() : "Service";
        checkedInAt = job.getCheckedInAt(); stageEnteredAt = job.getStageEnteredAt(); promisedAt = job.getPromisedAt();
        technicians = assignments.stream().map(assignment -> {
            TechnicianProfile profile = assignment.getTechnicianProfile();
            return new Technician(profile.getId(), profile.getUser().getId(), fullName(profile.getUser()));
        }).toList();
    }
    private static String fullName(User user) {
        return (user.getFirstName() + " " + (user.getLastName() == null ? "" : user.getLastName())).trim();
    }
}
