package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TechnicianRegisterRequestDTO extends StaffRegisterRequestDTO {
    @Size(max = 150)
    private String specialization;

    @PositiveOrZero private Short experienceYears;

    @Pattern(
            regexp = "available|unavailable|on_leave",
            message = "Availability must be available, unavailable, or on_leave")
    private String availabilityStatus;
}
