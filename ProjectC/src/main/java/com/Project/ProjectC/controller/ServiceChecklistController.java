package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.InspectionChecklistItemResponseDTO;
import com.Project.ProjectC.model.InspectionChecklistResponseDTO;
import com.Project.ProjectC.model.ServiceChecklistRequestDTO;
import com.Project.ProjectC.service.ServiceChecklistAdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.util.List;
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
@RequestMapping("/api/serviceChecklists")
@RequiredArgsConstructor
@Validated
public class ServiceChecklistController {
    private final ServiceChecklistAdminService service;

    @PostMapping
    public ResponseEntity<InspectionChecklistResponseDTO> create(
            @Valid @RequestBody ServiceChecklistRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public Page<InspectionChecklistResponseDTO> list(
            @RequestParam(required = false)
                    @Pattern(regexp = "active|inactive") String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(status, page, size);
    }

    @GetMapping("/{id}")
    public InspectionChecklistResponseDTO get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @GetMapping("/{id}/items")
    public List<InspectionChecklistItemResponseDTO> listItems(
            @PathVariable @Positive Long id,
            @RequestParam(required = false)
                    @Pattern(regexp = "active|inactive") String status) {
        return service.listItems(id, status);
    }

    @PutMapping("/{id}")
    public InspectionChecklistResponseDTO update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ServiceChecklistRequestDTO request) {
        return service.update(id, request);
    }
}
