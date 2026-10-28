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

    @Pattern(regexp = "active|inactive", message = "Status must be active or inactive")
    private String status;
}
