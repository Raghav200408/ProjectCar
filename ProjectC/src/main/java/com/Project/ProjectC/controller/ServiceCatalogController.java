package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.*;
import com.Project.ProjectC.service.ServiceCatalogService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ServiceCatalogController {
    private final ServiceCatalogService service;

    @PostMapping("/serviceCatalogs")
    public ResponseEntity<ServiceCatalogResponseDTO> createCatalog(
            @Valid @RequestBody ServiceCatalogRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createCatalog(request));
    }

    @GetMapping("/serviceCatalogs")
    public Page<ServiceCatalogResponseDTO> listCatalogs(
            @RequestParam(required = false) @Pattern(regexp = "active|inactive") String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.listCatalogs(status, page, size);
    }
    @GetMapping("/serviceCatalogs/management")
    public Page<ServiceCatalogResponseDTO> listCatalogsForManagement(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.listCatalogsForManagement(page, size);
    }

    @GetMapping("/serviceCatalogs/{id}")
    public ServiceCatalogResponseDTO getCatalog(@PathVariable @Positive Long id) {
        return service.getCatalog(id);
    }

    @PutMapping("/serviceCatalogs/{id}")
    public ServiceCatalogResponseDTO updateCatalog(
            @PathVariable @Positive Long id, @Valid @RequestBody ServiceCatalogRequestDTO request) {
        return service.updateCatalog(id, request);
    }

    @DeleteMapping("/serviceCatalogs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCatalog(@PathVariable @Positive Long id) { service.deleteCatalog(id); }

    @PostMapping("/services")
    public ResponseEntity<ServiceResponseDTO> createService(
            @Valid @RequestBody ServiceRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createService(request));
    }

    @GetMapping("/services")
    public Page<ServiceResponseDTO> listServices(
            @RequestParam(required = false) @Positive Long serviceCatalogId,
            @RequestParam(required = false) @Pattern(regexp = "active|inactive") String status,
            @RequestParam(required = false) Boolean individuallyBookable,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.listServices(serviceCatalogId, status, individuallyBookable, page, size);
    }
    @GetMapping("/services/management")
    public Page<ServiceResponseDTO> listServicesForManagement(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.listServicesForManagement(page, size);
    }

    @GetMapping("/services/{id}")
    public ServiceResponseDTO getService(@PathVariable @Positive Long id) {
        return service.getService(id);
    }

    @PutMapping("/services/{id}")
    public ServiceResponseDTO updateService(
            @PathVariable @Positive Long id, @Valid @RequestBody ServiceRequestDTO request) {
        return service.updateService(id, request);
    }

    @DeleteMapping("/services/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteService(@PathVariable @Positive Long id) { service.deleteService(id); }
    @PutMapping("/services/{id}/restore")
    public ServiceResponseDTO restoreService(@PathVariable @Positive Long id) { return service.restoreService(id); }
}
