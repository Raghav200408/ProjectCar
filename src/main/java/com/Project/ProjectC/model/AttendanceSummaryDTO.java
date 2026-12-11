package com.Project.ProjectC.model;

import java.time.LocalDate;
import java.util.List;

/** countedTo: the last day counted (the period end, or today if the period ends later). */
public record AttendanceSummaryDTO(
        LocalDate from, LocalDate to, LocalDate countedTo, int workingDays, List<AttendanceSummaryRowDTO> technicians) {}
