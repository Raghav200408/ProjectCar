package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.InspectionChecklist;

import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
public class InspectionChecklistResponseDTO {
    private final Long id;
    private final String name;
    private final String status;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public InspectionChecklistResponseDTO(InspectionChecklist checklist) {
        id = checklist.getId();
        name = checklist.getName();
        status = checklist.getStatus();
        createdAt = checklist.getCreatedAt();
        updatedAt = checklist.getUpdatedAt();
    }
}
