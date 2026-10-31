package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@Getter
@Setter
public class RescheduleBookingRequestDTO {
    @NotNull @Future private OffsetDateTime scheduledAt;
    @NotBlank @Size(max = 2000) private String reason;
}
