package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.InspectionChecklistItemRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistItemResponseDTO;
import com.Project.ProjectC.service.ServiceChecklistAdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/serviceChecklistItems")
@RequiredArgsConstructor
@Validated
public class ServiceChecklistItemController {
    private final ServiceChecklistAdminService service;

    @PostMapping
    public ResponseEntity<InspectionChecklistItemResponseDTO> create(
            @Valid @RequestBody InspectionChecklistItemRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createItem(request));
    }

    @GetMapping
    public Page<InspectionChecklistItemResponseDTO> list(
            @RequestParam @Positive Long checklistId,
            @RequestParam(required = false)
                    @Pattern(regexp = "active|inactive") String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.listItemPage(checklistId, status, page, size);
    }

    @GetMapping("/{id}")
    public InspectionChecklistItemResponseDTO get(@PathVariable @Positive Long id) {
        return service.getItem(id);
    }

    @PutMapping("/{id}")
    public InspectionChecklistItemResponseDTO update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody InspectionChecklistItemRequestDTO request) {
        return service.updateItem(id, request);
    }
}
