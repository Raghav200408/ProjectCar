package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.InspectionEvidence;

import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
public class InspectionEvidenceResponseDTO {
    private final Long id;
    private final Long inspectionResultId;
    private final Long bookingInspectionId;
    private final String fileUrl;
    private final String fileType;
    private final String caption;
    private final Long uploadedBy;
    private final OffsetDateTime createdAt;

    public InspectionEvidenceResponseDTO(InspectionEvidence evidence) {
        id = evidence.getId();
        inspectionResultId = evidence.getInspectionResult().getId();
        bookingInspectionId = evidence.getInspectionResult().getBookingInspection().getId();
        fileUrl = evidence.getFileUrl();
        fileType = evidence.getFileType();
        caption = evidence.getCaption();
        uploadedBy = evidence.getUploadedBy().getId();
        createdAt = evidence.getCreatedAt();
    }
}
