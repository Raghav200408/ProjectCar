package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.BookingInspectionResult;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
public class BookingInspectionResultResponseDTO {
    private final Long id;
    private final Long bookingInspectionId;
    private final Long bookingId;
    private final Long checklistItemId;
    private final String area;
    private final String checkName;
    private final String result;
    private final String technicianNotes;
    private final BigDecimal measurementValue;
    private final String measurementUnit;
    private final OffsetDateTime checkedAt;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public BookingInspectionResultResponseDTO(BookingInspectionResult inspectionResult) {
        id = inspectionResult.getId();
        bookingInspectionId = inspectionResult.getBookingInspection().getId();
        bookingId = inspectionResult.getBookingInspection().getBooking().getId();
        checklistItemId = inspectionResult.getChecklistItem().getId();
        area = inspectionResult.getChecklistItem().getArea();
        checkName = inspectionResult.getChecklistItem().getCheckName();
        result = inspectionResult.getResult();
        technicianNotes = inspectionResult.getTechnicianNotes();
        measurementValue = inspectionResult.getMeasurementValue();
        measurementUnit = inspectionResult.getMeasurementUnit();
        checkedAt = inspectionResult.getCheckedAt();
        createdAt = inspectionResult.getCreatedAt();
        updatedAt = inspectionResult.getUpdatedAt();
    }
}
