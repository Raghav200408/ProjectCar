package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;


public record TechnicianBookingStatusUpdate(
        @Pattern(
                regexp = "assigned|rejected|in_progress|paused|waiting_for_parts|completed|ready_for_pickup|cancelled",
                message = "Invalid booking status")
        @NotBlank(message = "status must not be empty")
        String status,
        String reason) {}
