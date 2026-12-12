package com.Project.ProjectC.model;

import java.time.LocalDate;

/** A day with no attendance: Sunday or a workshop holiday. */
public record AttendanceClosedDayDTO(LocalDate date, String reason) {}
