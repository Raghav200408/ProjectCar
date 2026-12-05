package com.Project.ProjectC.model;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record BookingInspectionMeasurementRequestDTO(
        @NotNull @Positive Long checklistItemReasonId,
        @NotNull @Digits(integer = 9, fraction = 3) BigDecimal measurementValue,
        @NotBlank @Size(max = 30) String measurementUnit) {}
