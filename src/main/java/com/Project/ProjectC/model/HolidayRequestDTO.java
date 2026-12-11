package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record HolidayRequestDTO(
        @NotNull(message = "Select a date.") LocalDate date,
        @NotBlank(message = "Enter a holiday name.") @Size(max = 100, message = "Use 100 characters or less.") String name) {}
