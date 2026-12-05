package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@Getter @Setter
public class CreateWorkshopJobRequestDTO {
    @NotNull @Positive private Long bookingId;
    @NotNull @Positive private Long technicianProfileId;
    @Size(max = 4000) private String notes;
    @Future private OffsetDateTime promisedAt;
}
