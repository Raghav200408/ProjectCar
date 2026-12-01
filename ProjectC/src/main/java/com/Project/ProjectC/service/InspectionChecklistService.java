package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.InspectionChecklist;
import com.Project.ProjectC.entity.Inspections;
import com.Project.ProjectC.model.InspectionChecklistRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistResponseDTO;
import com.Project.ProjectC.repository.InspectionChecklistRepository;
import com.Project.ProjectC.repository.InspectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class InspectionChecklistService {
    private final InspectionChecklistRepository checklists;
    private final InspectionRepository inspections;
    private final InspectionChecklistItemService itemService;

    @Transactional
    public InspectionChecklistResponseDTO create(InspectionChecklistRequestDTO request) {
        if (request.getInspectionId() == null) {
            throw badRequest("inspectionId is required when creating a checklist.");
        }
        Inspections inspection = inspections.findById(request.getInspectionId())
                .orElseThrow(() -> notFound("Inspection not found."));
        String name = request.getName().trim();
        if (checklists.existsByInspections_IdAndNameIgnoreCase(inspection.getId(), name)) {
            throw conflict("A checklist with this name already exists for the inspection.");
        }
        InspectionChecklist checklist = new InspectionChecklist();
        checklist.setInspections(inspection);
        apply(checklist, request);
        return new InspectionChecklistResponseDTO(checklists.saveAndFlush(checklist));
    }

    @Transactional(readOnly = true)
    public Page<InspectionChecklistResponseDTO> list(
            Long inspectionId, String status, int page, int size) {
        if (inspectionId != null && !inspections.existsById(inspectionId)) {
            throw notFound("Inspection not found.");
        }
        Pageable pageable = PageRequest.of(
                page, size,
                Sort.by("inspections.id").ascending().and(Sort.by("id").ascending()));
        return checklists.search(inspectionId, status, pageable)
                .map(InspectionChecklistResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public InspectionChecklistResponseDTO get(Long id) {
        return new InspectionChecklistResponseDTO(checklist(id));
    }

    @Transactional(readOnly = true)
    public java.util.List<com.Project.ProjectC.model.InspectionChecklistItemResponseDTO> listItems(
            Long checklistId, String status) {
        return itemService.listByChecklistId(checklistId, status);
    }

    @Transactional
    public InspectionChecklistResponseDTO update(Long id, InspectionChecklistRequestDTO request) {
        InspectionChecklist checklist = checklists.findForUpdate(id)
                .orElseThrow(() -> notFound("Inspection checklist not found."));
        if (request.getInspectionId() != null
                && !request.getInspectionId().equals(
                        checklist.getInspections() == null ? null : checklist.getInspections().getId())) {
            throw badRequest("Checklist inspection cannot be changed through this API.");
        }
        String name = request.getName().trim();
        Long inspectionId = checklist.getInspections() == null
                ? null : checklist.getInspections().getId();
        if (inspectionId != null
                && checklists.existsByInspections_IdAndNameIgnoreCaseAndIdNot(
                        inspectionId, name, id)) {
            throw conflict("A checklist with this name already exists for the inspection.");
        }
        apply(checklist, request);
        return new InspectionChecklistResponseDTO(checklists.saveAndFlush(checklist));
    }

    /** Soft-deletes a checklist so historical inspection rows remain valid. */
    @Transactional
    public void deactivate(Long id) {
        InspectionChecklist checklist = checklists.findForUpdate(id)
                .orElseThrow(() -> notFound("Inspection checklist not found."));
        checklist.setStatus("inactive");
        checklists.saveAndFlush(checklist);
    }

    private InspectionChecklist checklist(Long id) {
        return checklists.findDetailedById(id)
                .orElseThrow(() -> notFound("Inspection checklist not found."));
    }

    private void apply(InspectionChecklist checklist, InspectionChecklistRequestDTO request) {
        checklist.setName(request.getName().trim());
        if (request.getStatus() != null) checklist.setStatus(request.getStatus());
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
