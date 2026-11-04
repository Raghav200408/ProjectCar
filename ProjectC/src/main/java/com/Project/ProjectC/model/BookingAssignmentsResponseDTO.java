package com.Project.ProjectC.model;

public record BookingAssignmentsResponseDTO(
        String vehicle,
        String time,
        String registrationNumber,
        String service,
        String status
) {}
