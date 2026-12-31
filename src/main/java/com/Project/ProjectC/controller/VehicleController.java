package com.Project.ProjectC.controller;

import com.Project.ProjectC.security.AccessRules;
import com.Project.ProjectC.model.VehicleRequestDTO;
import com.Project.ProjectC.model.VehicleResponseDTO;
import com.Project.ProjectC.model.VehicleReportRequestDTO;
import com.Project.ProjectC.service.VehicleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {
    private final VehicleService service;

    @PostMapping
    public ResponseEntity<VehicleResponseDTO> createVehicle(
            @Valid @RequestBody VehicleRequestDTO request) {
        AccessRules.requireOwnCustomerId(request.getCustomerId());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createVehicle(request));
    }

    @PostMapping("/{id}/report")
    public VehicleResponseDTO saveVehicleReport(
            @PathVariable @Positive Long id,
            @Valid @RequestBody VehicleReportRequestDTO request) {
        return service.saveVehicleReport(id, request);
    }

    @GetMapping
    public Page<VehicleResponseDTO> listVehicles(
            @RequestParam(required = false) @Positive Long customerId,
            @RequestParam(required = false) @Pattern(regexp = "active|inactive") String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.listVehicles(customerId, status, page, size);
    }

    @GetMapping("/{id}")
    public VehicleResponseDTO getVehicle(@PathVariable @Positive Long id) {
        return service.getVehicle(id);
    }

    @PutMapping("/{id}")
    public VehicleResponseDTO updateVehicle(
            @PathVariable @Positive Long id, @Valid @RequestBody VehicleRequestDTO request) {
        AccessRules.requireOwnCustomerId(request.getCustomerId());
        return service.updateVehicle(id, request);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicle(@PathVariable @Positive Long id) {
        service.deleteVehicle(id);
        return ResponseEntity.noContent().build();
    }
}
