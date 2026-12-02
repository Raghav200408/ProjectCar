package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.InspectionType;

public record InspectionSummaryResponseDTO(Long id, String name, InspectionType type) {}
