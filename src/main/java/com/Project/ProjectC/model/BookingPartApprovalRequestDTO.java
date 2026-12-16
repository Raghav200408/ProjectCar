package com.Project.ProjectC.model;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;

public record BookingPartApprovalRequestDTO(
        @NotNull @Pattern(regexp = "approved|declined", message = "Decision must be approved or declined")
        String decision) {}
