package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.InspectionChecklist;
import com.Project.ProjectC.model.InspectionChecklistWithItemsResponseDTO;
import com.Project.ProjectC.model.InspectionChecklistRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistResponseDTO;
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
public class InspectionChecklistService {
    private final InspectionChecklistRepository checklists;
    private final InspectionChecklistItemService itemService;

    @Transactional
    public InspectionChecklistResponseDTO create(InspectionChecklistRequestDTO request) {
        InspectionChecklist checklist = new InspectionChecklist();
        apply(checklist, request);
        return new InspectionChecklistResponseDTO(checklists.saveAndFlush(checklist));
    }

    @Transactional(readOnly = true)
    public Page<InspectionChecklistResponseDTO> list(
            String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return checklists.search(status, pageable)
                .map(InspectionChecklistResponseDTO::new);
    }

    @Transactional(readOnly = true)
    public InspectionChecklistResponseDTO get(Long id) {
        return new InspectionChecklistResponseDTO(
                checklists.findDetailedById(id)
                        .orElseThrow(() -> notFound("Inspection checklist not found.")));
    }

//    @Transactional(readOnly = true)
//    public List<InspectionChecklistWithItemsResponseDTO> listItems() {
//        return checklists.findAll().stream()
//                .map(checklist -> new InspectionChecklistWithItemsResponseDTO(
//                        new InspectionChecklistResponseDTO(checklist),
//                        itemService.listByChecklistId(checklist.getId(), "active")))
//                .toList();
//    }

    @Transactional
    public InspectionChecklistResponseDTO update(
            Long id, InspectionChecklistRequestDTO request) {
        InspectionChecklist checklist =
                checklists.findForUpdate(id)
                        .orElseThrow(() -> notFound("Inspection checklist not found."));
        apply(checklist, request);
        return new InspectionChecklistResponseDTO(checklists.saveAndFlush(checklist));
    }

    private void apply(InspectionChecklist checklist, InspectionChecklistRequestDTO request) {
        checklist.setName(request.getName().trim());
        if (request.getStatus() != null) checklist.setStatus(request.getStatus());
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
