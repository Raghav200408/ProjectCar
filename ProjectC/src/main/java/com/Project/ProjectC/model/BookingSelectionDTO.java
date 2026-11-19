package com.Project.ProjectC.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingSelectionDTO {
    @Positive private Long serviceCatalogId;
    @Positive private Long serviceId;

    @AssertTrue(message = "Select either a service catalog or an individual service, not both")
    @JsonIgnore
    public boolean isServiceSelectionValid() {
        return (serviceCatalogId == null) != (serviceId == null);
    }
}
