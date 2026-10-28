package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.Vehicle;

import lombok.Getter;

import java.time.OffsetDateTime;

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
    private final String status;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public VehicleResponseDTO(Vehicle vehicle) {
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
        status = vehicle.getStatus();
        createdAt = vehicle.getCreatedAt();
        updatedAt = vehicle.getUpdatedAt();
    }
}
