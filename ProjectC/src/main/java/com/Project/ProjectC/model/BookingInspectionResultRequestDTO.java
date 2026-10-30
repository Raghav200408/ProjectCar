package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
public class BookingInspectionResultRequestDTO {
    @NotNull @Positive private Long bookingInspectionId;
    @NotNull @Positive private Long checklistItemId;

    @NotBlank
    @Pattern(
            regexp = "not_checked|good|attention_required|critical|not_applicable",
            message = "Invalid inspection result")
    private String result;

    private String technicianNotes;

    @Digits(integer = 9, fraction = 3)
    private BigDecimal measurementValue;

    @Size(max = 30)
    private String measurementUnit;

    private OffsetDateTime checkedAt;
}
