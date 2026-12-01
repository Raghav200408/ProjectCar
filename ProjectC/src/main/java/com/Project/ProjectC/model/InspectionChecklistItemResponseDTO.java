package com.Project.ProjectC.model;

import java.time.OffsetDateTime;
import java.util.List;

public record InspectionChecklistItemResponseDTO(Long id,
                                                 Long checklistId,
                                                 String checklistName,
                                                 String checkName,
                                                 String description,
                                                 Integer displayOrder,
                                                 boolean required,
                                                 List<String>options,
                                                 List<String> measure,
                                                 List<String> units,
                                                 List<InspectionChecklistItemReasonResponseDTO> reasons,
                                                 String status,
                                                 OffsetDateTime createdAt,
                                                 OffsetDateTime updatedAt) {
}
