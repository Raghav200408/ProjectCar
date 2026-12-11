package com.Project.ProjectC.model;

import java.time.LocalDate;
import java.util.List;

public record AttendanceSheetDTO(
        LocalDate from,
        LocalDate to,
        LocalDate today,
        List<AttendanceClosedDayDTO> closedDays,
        List<AttendanceTechnicianDTO> technicians,
        List<AttendanceRecordDTO> records) {}
