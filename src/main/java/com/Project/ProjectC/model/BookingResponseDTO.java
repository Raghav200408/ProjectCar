package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.Booking;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
public class BookingResponseDTO {
    private final Long id;
    private final String bookingReference;
    private final Long customerId;
    private final Long vehicleId;
    private final Long serviceCatalogId;
    private final Long serviceId;
    private final List<BookingSelectionResponseDTO> items;
    private final LocalDate preferredDate;
    private final String preferredTime;
    private final OffsetDateTime scheduledAt;
    private final OffsetDateTime rescheduledAt;
    private final OffsetDateTime previousScheduledAt;
    private final String rescheduleReason;
    private final String preferredContactMethod;
    private final String customerNotes;
    private final String managerNotes;
    private final String serviceAddress;
    private final String addressDetails;
    private final String landmark;
    private final Double latitude;
    private final Double longitude;
    private final String placeId;
    private final String pauseReason;
    private final BigDecimal bookingPrice;
    private final String currency;
    private final String status;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;
    private final OffsetDateTime cancelledAt;
    private final String cancelledBy;
    private final String cancellationReason;
    private final OffsetDateTime completedAt;
    private final OffsetDateTime startedAt;

    public BookingResponseDTO(Booking booking) {
        id = booking.getId();
        bookingReference = booking.getBookingReference();
        customerId = booking.getCustomer().getId();
        vehicleId = booking.getVehicle().getId();
        serviceCatalogId =
                booking.getServiceCatalog() == null ? null : booking.getServiceCatalog().getId();
        serviceId = booking.getServiceItem() == null ? null : booking.getServiceItem().getId();
        items = booking.getServiceSelections().stream()
                .map(BookingSelectionResponseDTO::new)
                .toList();
        preferredDate = booking.getPreferredDate();
        preferredTime = booking.getPreferredTime();
        scheduledAt = null;
        rescheduledAt = booking.getRescheduledAt();
        previousScheduledAt = booking.getPreviousScheduledAt();
        rescheduleReason = booking.getRescheduleReason();
        preferredContactMethod = booking.getPreferredContactMethod();
        customerNotes = booking.getCustomerNotes();
        managerNotes = booking.getManagerNotes();
        serviceAddress = booking.getServiceAddress();
        addressDetails = booking.getAddressDetails();
        landmark = booking.getLandmark();
        latitude = booking.getLatitude();
        longitude = booking.getLongitude();
        placeId = booking.getPlaceId();
        pauseReason = booking.getPauseReason();
        bookingPrice = booking.getBookingPrice();
        currency = booking.getCurrency();
        status = booking.getStatus();
        createdAt = booking.getCreatedAt();
        updatedAt = booking.getUpdatedAt();
        cancelledAt = booking.getCancelledAt();
        cancelledBy = booking.getCancelledBy();
        cancellationReason = booking.getCancellationReason();
        completedAt = booking.getCompletedAt();
        startedAt = booking.getStartedAt();
    }
}
