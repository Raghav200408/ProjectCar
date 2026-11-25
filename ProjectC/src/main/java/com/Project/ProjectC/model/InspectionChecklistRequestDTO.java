package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InspectionChecklistRequestDTO {
    @NotBlank
    @Size(max = 150)
    private String name;

    @Pattern(regexp = "active|inactive", message = "Status must be active or inactive")
    private String status;
}
