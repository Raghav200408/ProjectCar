package com.Project.ProjectC.model;

import lombok.Getter;

import java.util.List;

/** A checklist template together with every item a technician must complete. */
@Getter
public class InspectionChecklistWithItemsResponseDTO {
    private final InspectionChecklistResponseDTO checklist;
    private final List<InspectionChecklistItemResponseDTO> items;

    public InspectionChecklistWithItemsResponseDTO(
            InspectionChecklistResponseDTO checklist,
            List<InspectionChecklistItemResponseDTO> items) {
        this.checklist = checklist;
        this.items = items;
    }
}
