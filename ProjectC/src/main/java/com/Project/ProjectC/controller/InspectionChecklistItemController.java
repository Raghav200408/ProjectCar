package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.InspectionChecklistItemRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistItemResponseDTO;
import com.Project.ProjectC.service.InspectionChecklistItemService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inspectionChecklistItems")
@RequiredArgsConstructor
public class InspectionChecklistItemController {
    private final InspectionChecklistItemService service;

    @PostMapping
    public ResponseEntity<InspectionChecklistItemResponseDTO> create(
            @Valid @RequestBody InspectionChecklistItemRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public Page<InspectionChecklistItemResponseDTO> list(
            @RequestParam(required = false) @Positive Long checklistId,
            @RequestParam(required = false) @Size(max = 150) String area,
            @RequestParam(required = false)
                    @Pattern(regexp = "active|inactive") String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(checklistId, area, status, page, size);
    }

    @GetMapping("/{id}")
    public InspectionChecklistItemResponseDTO get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public InspectionChecklistItemResponseDTO update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody InspectionChecklistItemRequestDTO request) {
        return service.update(id, request);
    }
}
