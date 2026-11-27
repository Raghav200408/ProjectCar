package com.Project.ProjectC.model;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Map;

/** Serializes directly as checklist-name -> item-name -> reason options. */
public record InspectionDefinitionResponseDTO(
        Map<String, Map<String, InspectionChecklistItemDefinitionDTO>> checklists) {

    @JsonValue
    public Map<String, Map<String, InspectionChecklistItemDefinitionDTO>> jsonValue() {
        return checklists;
    }
}
