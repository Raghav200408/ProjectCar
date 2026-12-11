package com.Project.ProjectC.model;

import java.time.LocalDate;
import java.util.List;

/** Response of GET /api/technicians/schedule. */
public record TechnicianScheduleResponseDTO(
        LocalDate from,
        LocalDate to,
        List<TechnicianScheduleDTO> technicians,
        List<ScheduledJobDTO> unassigned,
        List<HolidayResponseDTO> holidays) {}
