package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ServiceChecklistRequestDTO(
        @NotBlank @Size(max = 150) String name,
        @Pattern(regexp = "active|inactive", message = "Status must be active or inactive")
                String status) {}