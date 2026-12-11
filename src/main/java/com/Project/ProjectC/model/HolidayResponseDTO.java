package com.Project.ProjectC.model;

import java.time.LocalDate;

/** affectedBookings = open bookings (not completed, cancelled or rejected) on this date. */
public record HolidayResponseDTO(Long id, LocalDate date, String name, long affectedBookings) {}
