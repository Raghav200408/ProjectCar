package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.InspectionChecklist;
import com.Project.ProjectC.entity.InspectionType;
import com.Project.ProjectC.model.InspectionChecklistItemRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistItemResponseDTO;
import com.Project.ProjectC.model.InspectionChecklistRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistResponseDTO;
import com.Project.ProjectC.model.ServiceChecklistRequestDTO;
import com.Project.ProjectC.repository.InspectionChecklistRepository;
import com.Project.ProjectC.repository.InspectionRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ServiceChecklistAdminService {
    private final InspectionRepository inspections;
    private final InspectionChecklistRepository checklists;
    private final InspectionChecklistService checklistService;
    private final InspectionChecklistItemService itemService;

    @Transactional
    public InspectionChecklistResponseDTO create(ServiceChecklistRequestDTO request) {
        return checklistService.create(checklistRequest(request));
    }

    @Transactional(readOnly = true)
    public Page<InspectionChecklistResponseDTO> list(
            String status, int page, int size) {
        return checklistService.list(serviceInspectionId(), status, page, size);
    }

    @Transactional(readOnly = true)
    public InspectionChecklistResponseDTO get(Long id) {
        requireServiceChecklist(id);
        return checklistService.get(id);
    }

    @Transactional(readOnly = true)
    public List<InspectionChecklistItemResponseDTO> listItems(
            Long checklistId, String status) {
        requireServiceChecklist(checklistId);
        return checklistService.listItems(checklistId, status);
    }

    @Transactional
    public InspectionChecklistResponseDTO update(
            Long id, ServiceChecklistRequestDTO request) {
        requireServiceChecklist(id);
        return checklistService.update(id, checklistRequest(request));
    }

    @Transactional
    public InspectionChecklistItemResponseDTO createItem(
            InspectionChecklistItemRequestDTO request) {
        requireServiceChecklist(request.getChecklistId());
        return itemService.create(request);
    }

    @Transactional(readOnly = true)
    public Page<InspectionChecklistItemResponseDTO> listItemPage(
            Long checklistId, String status, int page, int size) {
        requireServiceChecklist(checklistId);
        return itemService.list(checklistId, status, page, size);
    }

    @Transactional(readOnly = true)
    public InspectionChecklistItemResponseDTO getItem(Long id) {
        InspectionChecklistItemResponseDTO item = itemService.get(id);
        requireServiceChecklist(item.checklistId());
        return item;
    }

    @Transactional
    public InspectionChecklistItemResponseDTO updateItem(
            Long id, InspectionChecklistItemRequestDTO request) {
        InspectionChecklistItemResponseDTO existing = itemService.get(id);
        requireServiceChecklist(existing.checklistId());
        requireServiceChecklist(request.getChecklistId());
        return itemService.update(id, request);
    }

    private InspectionChecklistRequestDTO checklistRequest(
            ServiceChecklistRequestDTO request) {
        InspectionChecklistRequestDTO target = new InspectionChecklistRequestDTO();
        target.setInspectionId(serviceInspectionId());
        target.setName(request.name());
        target.setStatus(request.status());
        return target;
    }

    private Long serviceInspectionId() {
        return inspections.findFirstByType(InspectionType.service)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Service Checklist inspection type is not configured."))
                .getId();
    }

    private void requireServiceChecklist(Long id) {
        InspectionChecklist checklist = checklists.findDetailedById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Service checklist not found."));
        if (checklist.getInspections() == null
                || checklist.getInspections().getType() != InspectionType.service) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Service checklist not found.");
        }
    }
}
