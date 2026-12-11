package com.Project.ProjectC.model;

import java.util.List;

/** The saved mark and, for absent or half day, the technician's open jobs on that day. */
public record AttendanceMarkResultDTO(AttendanceRecordDTO record, List<AttendanceJobDTO> jobs) {}
