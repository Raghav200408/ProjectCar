package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class VehicleReportRequestDTO {
    @Size(max = 30) private String registrationNumber;
    @Size(max = 50) private String registrationRegion;
    @NotBlank @Size(max = 100) private String make;
    @NotBlank @Size(max = 100) private String model;
    @NotNull @Min(1900) @Max(2200) private Short manufacturingYear;
    @Size(max = 100) private String series;
    @Size(max = 100) private String variant;
    @Size(max = 50) private String colour;
    @Size(max = 50) private String vin;
    private LocalDate buildDate;
    @Size(max = 150) private String engine;
    @Min(1) @Max(20) private Integer cylinders;
    @Positive private Integer capacityCC;
    @Pattern(regexp = "petrol|diesel|electric|cng") private String fuel;
    @Pattern(regexp = "automatic|manual") private String transmission;
    @Pattern(regexp = "front_wheel_drive|rear_wheel_drive|all_wheel_drive|4x4")
    private String driveType;
    @Pattern(regexp = "hatchback|sedan|suv|mpv|pickup_truck") private String body;
    @Positive private Integer frontRideHeightRhMm;
    @Positive private Integer frontRideHeightLhMm;
    @Positive private Integer rearRideHeightRhMm;
    @Positive private Integer rearRideHeightLhMm;
    @Positive private Integer frontTyreWidth;
    @Positive private Integer frontTyreProfile;
    @Size(max = 30) private String frontRimSize;
    @Positive private Integer frontTyreLoadRating;
    @Positive private Integer rearTyreWidth;
    @Positive private Integer rearTyreProfile;
    @Size(max = 30) private String rearRimSize;
    @Positive private Integer rearTyreLoadRating;
    @Size(max = 10000) private String description;
}
