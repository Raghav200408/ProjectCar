package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.InspectionChecklistRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistResponseDTO;
import com.Project.ProjectC.service.InspectionChecklistService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inspectionChecklists")
@RequiredArgsConstructor
public class InspectionChecklistController {
    private final InspectionChecklistService service;

    @PostMapping
    public ResponseEntity<InspectionChecklistResponseDTO> create(
            @Valid @RequestBody InspectionChecklistRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public Page<InspectionChecklistResponseDTO> list(
            @RequestParam(required = false) @Positive Long serviceCatalogId,
            @RequestParam(required = false)
                    @Pattern(regexp = "active|inactive") String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(serviceCatalogId, status, page, size);
    }

    @GetMapping("/{id}")
    public InspectionChecklistResponseDTO get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public InspectionChecklistResponseDTO update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody InspectionChecklistRequestDTO request) {
        return service.update(id, request);
    }
}
