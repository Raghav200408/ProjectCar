package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InspectionChecklistRequestDTO {
    @Positive
    private Long inspectionId;

    @NotBlank
    @Size(max = 150)
    private String name;

    @Pattern(regexp = "active|inactive", message = "Status must be active or inactive")
    private String status;
}
