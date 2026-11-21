package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.InspectionChecklist;
import com.Project.ProjectC.entity.ServiceCatalog;
import com.Project.ProjectC.entity.ServiceItem;
import com.Project.ProjectC.model.InspectionChecklistWithItemsResponseDTO;
import com.Project.ProjectC.model.InspectionChecklistRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistResponseDTO;
import com.Project.ProjectC.repository.InspectionChecklistRepository;
import com.Project.ProjectC.repository.ServiceCatalogRepository;
import com.Project.ProjectC.repository.ServiceItemRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InspectionChecklistService {
    private final InspectionChecklistRepository checklists;
    private final ServiceCatalogRepository catalogs;
    private final ServiceItemRepository services;
    private final InspectionChecklistItemService itemService;

    @Transactional
    public InspectionChecklistResponseDTO create(InspectionChecklistRequestDTO request) {
        InspectionChecklist checklist = new InspectionChecklist();
        checklist.setServiceCatalog(catalog(request.getServiceCatalogId()));
        checklist.setService(service(request.getServiceId(), request.getServiceCatalogId()));
        apply(checklist, request);
        return new InspectionChecklistResponseDTO(checklists.saveAndFlush(checklist));
    }

    @Transactional(readOnly = true)
    public Page<InspectionChecklistResponseDTO> list(
            Long serviceCatalogId, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return checklists.search(serviceCatalogId, status, pageable)
                .map(InspectionChecklistResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public InspectionChecklistResponseDTO get(Long id) {
        return new InspectionChecklistResponseDTO(
                checklists.findDetailedById(id)
                        .orElseThrow(() -> notFound("Inspection checklist not found.")));
    }

    @Transactional(readOnly = true)
    public List<InspectionChecklistWithItemsResponseDTO> listWithItemsByCatalogId(Long catalogId) {
        catalog(catalogId);
        return checklists.findActiveByCatalogId(catalogId).stream()
                .map(checklist -> new InspectionChecklistWithItemsResponseDTO(
                        new InspectionChecklistResponseDTO(checklist),
                        itemService.listByChecklistId(checklist.getId(), "active")))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InspectionChecklistWithItemsResponseDTO> listWithItemsByServiceId(Long serviceId) {
        services.findByIdAndDeletedAtIsNull(serviceId)
                .orElseThrow(() -> notFound("Service not found."));
        return checklists.findActiveByServiceId(serviceId).stream()
                .map(checklist -> new InspectionChecklistWithItemsResponseDTO(
                        new InspectionChecklistResponseDTO(checklist),
                        itemService.listByChecklistId(checklist.getId(), "active")))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InspectionChecklistWithItemsResponseDTO> listItems() {
        return checklists.findAll().stream()
                .map(checklist -> new InspectionChecklistWithItemsResponseDTO(
                        new InspectionChecklistResponseDTO(checklist),
                        itemService.listByChecklistId(checklist.getId(), "active")))
                .toList();
    }

    @Transactional
    public InspectionChecklistResponseDTO update(
            Long id, InspectionChecklistRequestDTO request) {
        InspectionChecklist checklist =
                checklists.findForUpdate(id)
                        .orElseThrow(() -> notFound("Inspection checklist not found."));
        if (!checklist.getServiceCatalog().getId().equals(request.getServiceCatalogId())) {
            throw badRequest("Checklist service catalog cannot be changed through this API.");
        }
        apply(checklist, request);
        return new InspectionChecklistResponseDTO(checklists.saveAndFlush(checklist));
    }

    private void apply(InspectionChecklist checklist, InspectionChecklistRequestDTO request) {
        checklist.setName(request.getName().trim());
        checklist.setDescription(clean(request.getDescription()));
        if (request.getStatus() != null) checklist.setStatus(request.getStatus());
    }

    private ServiceCatalog catalog(Long id) {
        ServiceCatalog catalog =
                catalogs.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> notFound("Service catalog not found."));
        if (!"active".equals(catalog.getStatus())) {
            throw badRequest("Service catalog must be active.");
        }
        return catalog;
    }

    private ServiceItem service(Long serviceId, Long catalogId) {
        if (serviceId == null) return null;
        ServiceItem service = services.findByIdAndDeletedAtIsNull(serviceId)
                .orElseThrow(() -> notFound("Service not found."));
        if (!service.getServiceCatalog().getId().equals(catalogId)) {
            throw badRequest("Service must belong to the selected service catalog.");
        }
        return service;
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
