package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.BookingInspectionMeasurement;

import java.math.BigDecimal;

public record BookingInspectionMeasurementResponseDTO(
        Long id,
        Long checklistItemReasonId,
        String reason,
        BigDecimal measurementValue,
        String measurementUnit) {
    public BookingInspectionMeasurementResponseDTO(BookingInspectionMeasurement measurement) {
        this(
                measurement.getId(),
                measurement.getChecklistItemReason().getId(),
                measurement.getChecklistItemReason().getReason(),
                measurement.getMeasurementValue(),
                measurement.getMeasurementUnit());
    }
}
