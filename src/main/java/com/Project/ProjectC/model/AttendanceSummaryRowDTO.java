package com.Project.ProjectC.model;

/**
 * One technician's totals for a period. Counts only working days (Mon–Sat, not a holiday) up to today.
 * daysWorked = present + half of the half days. attendancePercent = daysWorked / workingDays × 100 (null if 0 days).
 */
public record AttendanceSummaryRowDTO(
        Long profileId,
        String name,
        String employeeCode,
        String specialization,
        int present,
        int halfDays,
        int absent,
        int notMarked,
        double daysWorked,
        Double attendancePercent) {}
