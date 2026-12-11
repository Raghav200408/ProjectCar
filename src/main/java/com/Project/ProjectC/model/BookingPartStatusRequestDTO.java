package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record BookingPartStatusRequestDTO(
        @NotBlank
        @Pattern(regexp = "requested|ordered|arrived|installed|cancelled",
                message = "Status must be requested, ordered, arrived, installed, or cancelled")
        String status) {
}
