package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.Vehicle;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.Getter;

@Getter
public class VehicleResponseDTO {
    private final Long id;
    private final Long customerId;
    private final String registrationNumber;
    private final String registrationRegion;
    private final String make;
    private final String model;
    private final Short manufacturingYear;
    private final String series;
    private final String variant;
    private final String colour;
    private final String imageBase64;
    private final String vin;
    private final LocalDate buildDate;
    private final String engine;
    private final Integer cylinders;
    private final Integer capacityCC;
    private final String fuel;
    private final String transmission;
    private final String driveType;
    private final String body;
    private final Integer frontRideHeightRhMm;
    private final Integer frontRideHeightLhMm;
    private final Integer rearRideHeightRhMm;
    private final Integer rearRideHeightLhMm;
    private final Integer frontTyreWidth;
    private final Integer frontTyreProfile;
    private final String frontRimSize;
    private final Integer frontTyreLoadRating;
    private final Integer rearTyreWidth;
    private final Integer rearTyreProfile;
    private final String rearRimSize;
    private final Integer rearTyreLoadRating;
    private final String description;
    private final String status;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public VehicleResponseDTO(Vehicle vehicle) {
        this(vehicle, true);
    }

    public VehicleResponseDTO(Vehicle vehicle, boolean includeImage) {
        id = vehicle.getId();
        customerId = vehicle.getCustomer().getId();
        registrationNumber = vehicle.getRegistrationNumber();
        registrationRegion = vehicle.getRegistrationRegion();
        make = vehicle.getMake();
        model = vehicle.getModel();
        manufacturingYear = vehicle.getManufacturingYear();
        series = vehicle.getSeries();
        variant = vehicle.getVariant();
        colour = vehicle.getColour();
        imageBase64 = includeImage ? vehicle.getImageBase64() : null;
        vin = vehicle.getVin();
        buildDate = vehicle.getBuildDate();
        engine = vehicle.getEngine();
        cylinders = vehicle.getCylinders();
        capacityCC = vehicle.getCapacityCC();
        fuel = vehicle.getFuel();
        transmission = vehicle.getTransmission();
        driveType = vehicle.getDriveType();
        body = vehicle.getBody();
        frontRideHeightRhMm = vehicle.getFrontRideHeightRhMm();
        frontRideHeightLhMm = vehicle.getFrontRideHeightLhMm();
        rearRideHeightRhMm = vehicle.getRearRideHeightRhMm();
        rearRideHeightLhMm = vehicle.getRearRideHeightLhMm();
        frontTyreWidth = vehicle.getFrontTyreWidth();
        frontTyreProfile = vehicle.getFrontTyreProfile();
        frontRimSize = vehicle.getFrontRimSize();
        frontTyreLoadRating = vehicle.getFrontTyreLoadRating();
        rearTyreWidth = vehicle.getRearTyreWidth();
        rearTyreProfile = vehicle.getRearTyreProfile();
        rearRimSize = vehicle.getRearRimSize();
        rearTyreLoadRating = vehicle.getRearTyreLoadRating();
        description = vehicle.getDescription();
        status = vehicle.getStatus();
        createdAt = vehicle.getCreatedAt();
        updatedAt = vehicle.getUpdatedAt();
    }
}
