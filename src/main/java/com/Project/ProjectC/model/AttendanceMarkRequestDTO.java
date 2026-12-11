package com.Project.ProjectC.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** status: present, absent or half_day. half (half_day only): the half the technician is off, first_half (morning) or second_half (afternoon). */
public record AttendanceMarkRequestDTO(
        @NotBlank @Pattern(regexp = "present|absent|half_day", message = "Select present, absent or half day.") String status,
        @Pattern(regexp = "first_half|second_half", message = "Select the first half or the second half.") String half,
        @Size(max = 200, message = "The note can have 200 characters or less.") String note) {}
