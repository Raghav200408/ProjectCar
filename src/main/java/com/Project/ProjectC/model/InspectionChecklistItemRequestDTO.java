package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class InspectionChecklistItemRequestDTO {
    @NotNull @Positive private Long checklistId;

    @NotBlank
    @Size(max = 200)
    private String checkName;

    private String description;

    @NotNull @Positive private Integer displayOrder;
    @NotNull private Boolean required;

    @Pattern(regexp = "active|inactive", message = "Status must be active or inactive")
    private String status;

    private List<InspectionChecklistItemReasonRequestDTO> reasons;
}
