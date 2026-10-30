package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.InspectionChecklist;

import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
public class InspectionChecklistResponseDTO {
    private final Long id;
    private final Long serviceCatalogId;
    private final String serviceCatalogName;
    private final String name;
    private final String description;
    private final String status;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public InspectionChecklistResponseDTO(InspectionChecklist checklist) {
        id = checklist.getId();
        serviceCatalogId = checklist.getServiceCatalog().getId();
        serviceCatalogName = checklist.getServiceCatalog().getName();
        name = checklist.getName();
        description = checklist.getDescription();
        status = checklist.getStatus();
        createdAt = checklist.getCreatedAt();
        updatedAt = checklist.getUpdatedAt();
    }
}
