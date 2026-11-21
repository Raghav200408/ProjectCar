package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.InspectionChecklistRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistResponseDTO;
import com.Project.ProjectC.model.InspectionChecklistItemResponseDTO;
import com.Project.ProjectC.model.InspectionChecklistWithItemsResponseDTO;
import com.Project.ProjectC.service.InspectionChecklistService;
import com.Project.ProjectC.service.InspectionChecklistItemService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inspectionChecklists")
@RequiredArgsConstructor
public class InspectionChecklistController {
    private final InspectionChecklistService service;
    private final InspectionChecklistItemService itemService;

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

    @GetMapping("/by-service-catalog/{serviceCatalogId}/with-items")
    public List<InspectionChecklistWithItemsResponseDTO> listWithItemsByCatalog(
            @PathVariable @Positive Long serviceCatalogId) {
        return service.listWithItemsByCatalogId(serviceCatalogId);
    }

    @GetMapping("/by-service/{serviceId}/with-items")
    public List<InspectionChecklistWithItemsResponseDTO> listWithItemsByService(
            @PathVariable @Positive Long serviceId) {
        return service.listWithItemsByServiceId(serviceId);
    }

    @GetMapping("/checklist")
    public List<InspectionChecklistWithItemsResponseDTO> allChecklistItems() {
        return service.listItems();
    }

    /** Gets every checklist item mapped to the requested checklist. */
    @GetMapping("/{checklistId}/items")
    public List<InspectionChecklistItemResponseDTO> listItems(
            @PathVariable @Positive Long checklistId,
            @RequestParam(required = false)
                    @Pattern(regexp = "active|inactive") String status) {
        return itemService.listByChecklistId(checklistId, status);
    }

    @PutMapping("/{id}")
    public InspectionChecklistResponseDTO update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody InspectionChecklistRequestDTO request) {
        return service.update(id, request);
    }
}
