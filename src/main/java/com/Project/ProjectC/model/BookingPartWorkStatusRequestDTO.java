package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookingPartWorkStatusRequestDTO(
        @NotBlank
        @Pattern(regexp = "pending|in_progress|completed",
                message = "Status must be pending, in_progress, or completed")
        String status,
        @Size(max = 2000) String technicianNotes,
        @Size(max = 1500000) String imageBase64) {
}
