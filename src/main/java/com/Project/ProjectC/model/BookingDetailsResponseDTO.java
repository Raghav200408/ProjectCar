package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.Booking;
import com.Project.ProjectC.entity.ServiceCatalog;
import com.Project.ProjectC.entity.ServiceItem;
import com.Project.ProjectC.entity.Vehicle;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
public class BookingDetailsResponseDTO {
    private final Long bookingId;
    private final String bookingReference;
    private final String bookingStatus;
    private final String pauseReason;
    private final Long vehicleId;
    private final Long serviceId;
    private final Long serviceCatalogId;
    private final String vehicleMake;
    private final String vehicleModel;
    private final String vehicleMakeModel;
    private final String registrationNumber;
    private final Short manufacturingYear;
    private final String series;
    private final String variant;
    private final String colour;
    private final String customerName;
    private final String customerMobileNumber;
    private final String customerConcern;
    private final String managerConcern;
    private final String jobServiceType;
    private final String serviceSelectionType;
    private final LocalDate scheduledDate;
    private final String scheduledTime;
    private final OffsetDateTime scheduledAt;
    private final BigDecimal bookingPrice;
    private final String currency;
    private final List<BookingSelectionResponseDTO> items;
    private final String serviceAddress;
    private final String addressDetails;
    private final String landmark;
    private final Double latitude;
    private final Double longitude;
    private final String placeId;

    public BookingDetailsResponseDTO(Booking booking, String assignmentManagerNotes) {
        bookingId = booking.getId();
        bookingReference = booking.getBookingReference();
        bookingStatus = booking.getStatus();
        pauseReason = booking.getPauseReason();

        Vehicle vehicle = booking.getVehicle();
        vehicleId = vehicle.getId();
        vehicleMake = vehicle.getMake();
        vehicleModel = vehicle.getModel();
        vehicleMakeModel = (vehicleMake + " " + vehicleModel).trim();
        registrationNumber = vehicle.getRegistrationNumber();
        manufacturingYear = vehicle.getManufacturingYear();
        series = vehicle.getSeries();
        variant = vehicle.getVariant();
        colour = vehicle.getColour();

        customerName = java.util.stream.Stream.of(
                        booking.getCustomer().getFirstName(), booking.getCustomer().getLastName())
                .filter(name -> name != null && !name.isBlank())
                .collect(java.util.stream.Collectors.joining(" "));
        customerMobileNumber = booking.getCustomer().getPhone();
        customerConcern = booking.getCustomerNotes();
        managerConcern = assignmentManagerNotes;

        ServiceCatalog catalog = booking.getServiceCatalog();
        ServiceItem item = booking.getServiceItem();
        serviceId = item == null ? null : item.getId();
        serviceCatalogId = catalog != null
                ? catalog.getId()
                : item == null ? null : item.getServiceCatalog().getId();
        if (item != null) {
            jobServiceType = booking.getServiceDisplayName();
            serviceSelectionType = "individual";
        } else if (catalog != null) {
            jobServiceType = booking.getServiceDisplayName();
            serviceSelectionType = "package";
        } else {
            jobServiceType = null;
            serviceSelectionType = null;
        }

        scheduledAt = null;
        scheduledDate = booking.getPreferredDate();
        scheduledTime = booking.getPreferredTime();
        bookingPrice = booking.getBookingPrice();
        currency = booking.getCurrency();
        items = booking.getServiceSelections().stream()
                .map(BookingSelectionResponseDTO::new).toList();
        serviceAddress = booking.getServiceAddress();
        addressDetails = booking.getAddressDetails();
        landmark = booking.getLandmark();
        latitude = booking.getLatitude();
        longitude = booking.getLongitude();
        placeId = booking.getPlaceId();
    }
}
