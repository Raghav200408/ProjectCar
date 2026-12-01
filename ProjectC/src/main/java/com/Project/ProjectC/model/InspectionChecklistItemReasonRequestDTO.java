package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InspectionChecklistItemReasonRequestDTO(
        @NotBlank @Size(max = 500) String reason,
        boolean measurable,
        @Size(max = 100) String units) {
}
