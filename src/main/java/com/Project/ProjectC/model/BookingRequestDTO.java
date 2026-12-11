package com.Project.ProjectC.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class BookingRequestDTO {
    @NotNull @Positive private Long customerId;
    @NotNull @Positive private Long vehicleId;
    @Positive private Long serviceCatalogId;
    @Positive private Long serviceId;
    @Size(max = 20, message = "A cart can contain at most 20 services or packages")
    private List<@Valid BookingSelectionDTO> items;
    @NotNull private LocalDate preferredDate;

    @NotBlank
    @Pattern(
            regexp = "^(morning|afternoon|no_preference|(?:0[1-9]|1[0-2]):[0-5][0-9] (?:AM|PM))$",
            message = "Preferred time must be an exact time such as 09:00 AM")
    private String preferredTime;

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
            regexp = "requested|confirmed|assigned|in_progress|paused|waiting_for_parts|all_parts_arrived|completed|cancelled|rejected",
            message = "Invalid booking status")
    private String status;

    @AssertTrue(message = "Select either a service catalog or an individual service, not both")
    @JsonIgnore
    public boolean isServiceSelectionValid() {
        if (items != null && !items.isEmpty()) {
            return (serviceCatalogId == null && serviceId == null)
                    || ((serviceCatalogId == null) != (serviceId == null));
        }
        return (serviceCatalogId == null) != (serviceId == null);
    }

    @AssertTrue(message = "Booking selections are invalid")
    @JsonIgnore
    public boolean isCartSelectionConsistent() {
        return items == null || items.stream().noneMatch(item -> item == null);
    }
}
