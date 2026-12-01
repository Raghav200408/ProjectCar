package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InspectionChecklistItemReasonRequestDTO(
        Long id,
        @NotBlank @Size(max = 500) String reason,
        boolean measurable,
        @Size(max = 100) String units) {
}
