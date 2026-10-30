package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.InspectionChecklistItem;

import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
public class InspectionChecklistItemResponseDTO {
    private final Long id;
    private final Long checklistId;
    private final String checklistName;
    private final String area;
    private final String checkName;
    private final String description;
    private final Integer displayOrder;
    private final boolean required;
    private final String status;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public InspectionChecklistItemResponseDTO(InspectionChecklistItem item) {
        id = item.getId();
        checklistId = item.getChecklist().getId();
        checklistName = item.getChecklist().getName();
        area = item.getArea();
        checkName = item.getCheckName();
        description = item.getDescription();
        displayOrder = item.getDisplayOrder();
        required = item.isRequired();
        status = item.getStatus();
        createdAt = item.getCreatedAt();
        updatedAt = item.getUpdatedAt();
    }
}
