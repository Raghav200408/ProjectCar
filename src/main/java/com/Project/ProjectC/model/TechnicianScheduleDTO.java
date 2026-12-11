package com.Project.ProjectC.model;

import java.util.List;

/** One technician and the jobs in the requested date range. */
public record TechnicianScheduleDTO(
        Long profileId,
        Long userId,
        String name,
        String employeeCode,
        String specialization,
        String availabilityStatus,
        List<ScheduledJobDTO> jobs) {}
