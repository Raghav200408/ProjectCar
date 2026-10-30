package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.InspectionEvidenceRequestDTO;
import com.Project.ProjectC.model.InspectionEvidenceResponseDTO;
import com.Project.ProjectC.service.InspectionEvidenceService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inspectionEvidence")
@RequiredArgsConstructor
public class InspectionEvidenceController {
    private final InspectionEvidenceService service;

    @PostMapping
    public ResponseEntity<InspectionEvidenceResponseDTO> create(
            @Valid @RequestBody InspectionEvidenceRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public Page<InspectionEvidenceResponseDTO> list(
            @RequestParam(required = false) @Positive Long inspectionResultId,
            @RequestParam(required = false)
                    @Pattern(regexp = "image|video") String fileType,
            @RequestParam(required = false) @Positive Long uploadedBy,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(inspectionResultId, fileType, uploadedBy, page, size);
    }

    @GetMapping("/{id}")
    public InspectionEvidenceResponseDTO get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public InspectionEvidenceResponseDTO update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody InspectionEvidenceRequestDTO request) {
        return service.update(id, request);
    }
}
