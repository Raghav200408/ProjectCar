package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;


public record TechnicianBookingStatusUpdate(
        @Pattern(
                regexp = "assigned|rejected|in_progress|completed|cancelled",
                message = "Invalid assignment status")
        @NotBlank(message = "status must not be empty")
        String status) {}
