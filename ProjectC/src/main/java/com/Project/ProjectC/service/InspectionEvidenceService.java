package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.BookingInspectionResult;
import com.Project.ProjectC.entity.InspectionEvidence;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.model.InspectionEvidenceRequestDTO;
import com.Project.ProjectC.model.InspectionEvidenceResponseDTO;
import com.Project.ProjectC.repository.BookingInspectionResultRepository;
import com.Project.ProjectC.repository.InspectionEvidenceRepository;
import com.Project.ProjectC.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class InspectionEvidenceService {
    private final InspectionEvidenceRepository evidenceRepository;
    private final BookingInspectionResultRepository results;
    private final UserRepository users;

    @Transactional
    public InspectionEvidenceResponseDTO create(InspectionEvidenceRequestDTO request) {
        InspectionEvidence evidence = new InspectionEvidence();
        evidence.setInspectionResult(result(request.getInspectionResultId()));
        evidence.setUploadedBy(user(request.getUploadedBy()));
        apply(evidence, request);
        return new InspectionEvidenceResponseDTO(evidenceRepository.saveAndFlush(evidence));
    }

    @Transactional(readOnly = true)
    public Page<InspectionEvidenceResponseDTO> list(
            Long inspectionResultId, String fileType, Long uploadedBy, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return evidenceRepository.search(inspectionResultId, fileType, uploadedBy, pageable)
                .map(InspectionEvidenceResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public InspectionEvidenceResponseDTO get(Long id) {
        return new InspectionEvidenceResponseDTO(
                evidenceRepository.findDetailedById(id)
                        .orElseThrow(() -> notFound("Inspection evidence not found.")));
    }

    @Transactional
    public InspectionEvidenceResponseDTO update(
            Long id, InspectionEvidenceRequestDTO request) {
        InspectionEvidence evidence =
                evidenceRepository.findDetailedById(id)
                        .orElseThrow(() -> notFound("Inspection evidence not found."));
        if (!evidence.getInspectionResult().getId().equals(request.getInspectionResultId())
                || !evidence.getUploadedBy().getId().equals(request.getUploadedBy())) {
            throw badRequest(
                    "Inspection result and uploader cannot be changed through this API.");
        }
        apply(evidence, request);
        return new InspectionEvidenceResponseDTO(evidenceRepository.saveAndFlush(evidence));
    }

    private void apply(InspectionEvidence evidence, InspectionEvidenceRequestDTO request) {
        evidence.setFileUrl(request.getFileUrl().trim());
        evidence.setFileType(request.getFileType());
        evidence.setCaption(clean(request.getCaption()));
    }

    private BookingInspectionResult result(Long id) {
        return results.findDetailedById(id)
                .orElseThrow(() -> notFound("Booking inspection result not found."));
    }

    private User user(Long id) {
        User user =
                users.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> notFound("Uploader not found."));
        if (!"active".equals(user.getStatus())) {
            throw badRequest("Uploader account must be active.");
        }
        return user;
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
