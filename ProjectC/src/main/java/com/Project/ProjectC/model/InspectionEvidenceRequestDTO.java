package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InspectionEvidenceRequestDTO {
    @NotNull @Positive private Long inspectionResultId;

    @NotBlank
    @Size(max = 2000)
    private String fileUrl;

    @NotBlank
    @Pattern(regexp = "image|video", message = "File type must be image or video")
    private String fileType;

    private String caption;
    @NotNull @Positive private Long uploadedBy;
}
