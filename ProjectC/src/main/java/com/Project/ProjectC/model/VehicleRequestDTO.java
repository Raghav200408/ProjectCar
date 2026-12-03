package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VehicleRequestDTO {
    @NotNull @Positive private Long customerId;

    @Size(max = 30)
    private String registrationNumber;

    @Size(max = 50)
    private String registrationRegion;

    @NotBlank
    @Size(max = 100)
    private String make;

    @NotBlank
    @Size(max = 100)
    private String model;

    @NotNull
    @Min(1900)
    @Max(2200)
    private Short manufacturingYear;

    @Size(max = 100)
    private String series;

    @Size(max = 100)
    private String variant;

    @Size(max = 50)
    private String colour;

    @Pattern(
            regexp = "petrol|diesel|electric|cng",
            message = "Fuel must be petrol, diesel, electric, or cng")
    private String fuel;

    @Pattern(
            regexp = "front_wheel_drive|rear_wheel_drive|all_wheel_drive|4x4",
            message = "Select a valid drive type")
    private String driveType;

    @Pattern(
            regexp = "automatic|manual",
            message = "Transmission must be automatic or manual")
    private String transmission;

    @Pattern(
            regexp = "hatchback|sedan|suv|mpv|pickup_truck",
            message = "Select a valid body type")
    private String body;

    @Positive
    private Integer capacityCC;

    @Size(max = 2800000, message = "Vehicle picture is too large")
    private String imageBase64;

    @Pattern(regexp = "active|inactive", message = "Status must be active or inactive")
    private String status;
}
