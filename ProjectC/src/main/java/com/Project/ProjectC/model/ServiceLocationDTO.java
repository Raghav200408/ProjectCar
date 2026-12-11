package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.Booking;

/** Where the customer wants the work done. Latitude and longitude are null for a typed address. */
public record ServiceLocationDTO(
        String serviceAddress,
        String addressDetails,
        String landmark,
        Double latitude,
        Double longitude,
        String placeId) {

    /** The booking's location, or null when the booking has none (bookings made before locations). */
    public static ServiceLocationDTO of(Booking booking) {
        if (booking.getServiceAddress() == null) return null;
        return new ServiceLocationDTO(
                booking.getServiceAddress(),
                booking.getAddressDetails(),
                booking.getLandmark(),
                booking.getLatitude(),
                booking.getLongitude(),
                booking.getPlaceId());
    }
}
