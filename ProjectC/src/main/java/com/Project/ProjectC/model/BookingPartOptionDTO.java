package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.InspectionChecklistItem;

public record BookingPartOptionDTO(
        Long checklistItemId,
        Long checklistId,
        String checklistName,
        String name) {

    public BookingPartOptionDTO(InspectionChecklistItem item) {
        this(
                item.getId(),
                item.getChecklist().getId(),
                item.getChecklist().getName(),
                item.getCheckName());
    }
}
