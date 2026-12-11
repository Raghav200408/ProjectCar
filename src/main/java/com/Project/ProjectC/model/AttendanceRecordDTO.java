package com.Project.ProjectC.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/** openJobs: jobs of this technician on this day that are not completed (filled for absent and half day). */
public record AttendanceRecordDTO(
        Long technicianProfileId,
        LocalDate date,
        String status,
        String half,
        String note,
        OffsetDateTime markedAt,
        int openJobs) {}
