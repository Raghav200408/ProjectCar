package com.Project.ProjectC.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
public class BookingRequestDTO {
    @NotNull @Positive private Long customerId;
    @NotNull @Positive private Long vehicleId;
    @Positive private Long serviceCatalogId;
    @Positive private Long serviceId;
    @NotNull private LocalDate preferredDate;

    @NotBlank
    @Pattern(
            regexp = "morning|afternoon|no_preference",
            message = "Preferred time must be morning, afternoon, or no_preference")
    private String preferredTime;

    private OffsetDateTime scheduledAt;

    @NotBlank
    @Pattern(
            regexp = "phone|sms|email",
            message = "Preferred contact method must be phone, sms, or email")
    private String preferredContactMethod;

    private String customerNotes;
    private String managerNotes;

    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal bookingPrice;

    @Pattern(regexp = "[A-Z]{3}", message = "Currency must contain three uppercase letters")
    private String currency;

    @Pattern(
            regexp = "requested|confirmed|assigned|in_progress|completed|cancelled|rejected",
            message = "Invalid booking status")
    private String status;

    @AssertTrue(message = "Select either a service catalog or an individual service, not both")
    @JsonIgnore
    public boolean isServiceSelectionValid() {
        return (serviceCatalogId == null) != (serviceId == null);
    }
}
