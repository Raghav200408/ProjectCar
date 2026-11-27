package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.InspectionChecklist;
import com.Project.ProjectC.entity.InspectionChecklistItem;
import com.Project.ProjectC.model.InspectionChecklistItemRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistItemResponseDTO;
import com.Project.ProjectC.repository.InspectionChecklistItemRepository;
import com.Project.ProjectC.repository.InspectionChecklistRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InspectionChecklistItemService {
//    private final InspectionChecklistItemRepository items;
//    private final InspectionChecklistRepository checklists;
//
//    @Transactional
//    public InspectionChecklistItemResponseDTO create(
//            InspectionChecklistItemRequestDTO request) {
//        InspectionChecklistItem item = new InspectionChecklistItem();
//        item.setChecklist(checklist(request.getChecklistId()));
//        apply(item, request);
//        return new InspectionChecklistItemResponseDTO(items.saveAndFlush(item));
//    }
//
//    @Transactional(readOnly = true)
//    public Page<InspectionChecklistItemResponseDTO> list(
//            Long checklistId, String status, int page, int size) {
//        Pageable pageable =
//                PageRequest.of(
//                        page,
//                        size,
//                        Sort.by("checklist.id").ascending()
//                                .and(Sort.by("displayOrder").ascending())
//                                .and(Sort.by("id").ascending()));
//        return items.search(checklistId, status, pageable)
//                .map(InspectionChecklistItemResponseDTO::new);
//    }
//
//    @Transactional(readOnly = true)
//    public InspectionChecklistItemResponseDTO get(Long id) {
//        return new InspectionChecklistItemResponseDTO(
//                items.findDetailedById(id)
//                        .orElseThrow(() -> notFound("Inspection checklist item not found.")));
//    }
//
//    /** Returns every item that belongs to one checklist, in technician display order. */
//    @Transactional(readOnly = true)
//    public List<InspectionChecklistItemResponseDTO> listByChecklistId(
//            Long checklistId, String status) {
//        if (!checklists.existsById(checklistId)) {
//            throw notFound("Inspection checklist not found.");
//        }
//        return items.findAllByChecklistId(checklistId, status).stream()
//                .map(InspectionChecklistItemResponseDTO::new)
//                .toList();
//    }
//
//    @Transactional
//    public InspectionChecklistItemResponseDTO update(
//            Long id, InspectionChecklistItemRequestDTO request) {
//        InspectionChecklistItem item =
//                items.findForUpdate(id)
//                        .orElseThrow(() -> notFound("Inspection checklist item not found."));
//        if (!item.getChecklist().getId().equals(request.getChecklistId())) {
//            throw badRequest("Checklist item parent cannot be changed through this API.");
//        }
//        apply(item, request);
//        return new InspectionChecklistItemResponseDTO(items.saveAndFlush(item));
//    }
//
//    private void apply(
//            InspectionChecklistItem item, InspectionChecklistItemRequestDTO request) {
//        item.setCheckName(request.getCheckName().trim());
//        item.setDescription(clean(request.getDescription()));
//        item.setDisplayOrder(request.getDisplayOrder());
//        item.setRequired(request.getRequired());
//        if (request.getStatus() != null) item.setStatus(request.getStatus());
//    }
//
//    private InspectionChecklist checklist(Long id) {
//        InspectionChecklist checklist =
//                checklists.findDetailedById(id)
//                        .orElseThrow(() -> notFound("Inspection checklist not found."));
//        if (!"active".equals(checklist.getStatus())) {
//            throw badRequest("Inspection checklist must be active.");
//        }
//        return checklist;
//    }
//
//    private String clean(String value) {
//        return value == null || value.isBlank() ? null : value.trim();
//    }
//
//    private ResponseStatusException badRequest(String message) {
//        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
//    }
//
//    private ResponseStatusException notFound(String message) {
//        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
//    }
}
