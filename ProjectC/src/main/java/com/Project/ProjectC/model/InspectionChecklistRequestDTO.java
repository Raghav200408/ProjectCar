package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InspectionChecklistRequestDTO {
    @NotNull @Positive private Long serviceCatalogId;

    @Positive private Long serviceId;

    @NotBlank
    @Size(max = 150)
    private String name;

    private String description;

    @Pattern(regexp = "active|inactive", message = "Status must be active or inactive")
    private String status;
}
