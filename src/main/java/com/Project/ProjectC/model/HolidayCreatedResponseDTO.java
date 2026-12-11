package com.Project.ProjectC.model;

import java.util.List;

public record HolidayCreatedResponseDTO(HolidayResponseDTO holiday, List<AffectedBookingDTO> affectedBookings) {}
