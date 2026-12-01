package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.InspectionChecklist;
import java.time.OffsetDateTime;
import lombok.Getter;

@Getter
public class InspectionChecklistResponseDTO {
    private final Long id;
    private final Long inspectionId;
    private final String inspectionName;
    private final String name;
    private final String status;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public InspectionChecklistResponseDTO(InspectionChecklist checklist) {
        id = checklist.getId();
        inspectionId = checklist.getInspections() == null ? null : checklist.getInspections().getId();
        inspectionName = checklist.getInspections() == null ? null : checklist.getInspections().getName();
        name = checklist.getName();
        status = checklist.getStatus();
        createdAt = checklist.getCreatedAt();
        updatedAt = checklist.getUpdatedAt();
    }
}
