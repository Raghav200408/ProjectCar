package com.Project.ProjectC.model;

import java.util.List;

public record InspectionChecklistItemDefinitionDTO(
        Long checklistId,
        Long checklistItemId,
        List<InspectionChecklistItemOptionDTO> options,
        List<InspectionChecklistItemMeasurementDTO> measurable) {}
