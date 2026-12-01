package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.InspectionChecklist;
import com.Project.ProjectC.entity.InspectionChecklistItem;
import com.Project.ProjectC.entity.InspectionChecklistItemReason;
import com.Project.ProjectC.model.InspectionChecklistItemRequestDTO;
import com.Project.ProjectC.model.InspectionChecklistItemResponseDTO;
import com.Project.ProjectC.repository.InspectionChecklistItemReasonRepository;
import com.Project.ProjectC.repository.BookingInspectionMeasurementRepository;
import com.Project.ProjectC.repository.InspectionChecklistItemRepository;
import com.Project.ProjectC.repository.InspectionChecklistRepository;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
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
public class InspectionChecklistItemService {
    private final InspectionChecklistItemRepository items;
    private final InspectionChecklistRepository checklists;
    private final InspectionChecklistItemReasonRepository reasons;
    private final BookingInspectionMeasurementRepository measurements;

    @Transactional
    public InspectionChecklistItemResponseDTO create(InspectionChecklistItemRequestDTO request) {
        InspectionChecklist checklist = activeChecklist(request.getChecklistId());
        String name = request.getCheckName().trim();
        if (items.existsByChecklist_IdAndCheckNameIgnoreCase(checklist.getId(), name)) {
            throw conflict("A checklist item with this name already exists in the checklist.");
        }
        InspectionChecklistItem item = new InspectionChecklistItem();
        item.setChecklist(checklist);
        apply(item, request);
        item = items.saveAndFlush(item);
        replaceReasons(item, request.getReasons());
        return toResponse(item, reasons.findByChecklistItemIds(List.of(item.getId())));
    }

    @Transactional(readOnly = true)
    public Page<InspectionChecklistItemResponseDTO> list(
            Long checklistId, String status, int page, int size) {
        if (checklistId != null && !checklists.existsById(checklistId)) {
            throw notFound("Inspection checklist not found.");
        }
        Pageable pageable = PageRequest.of(
                page, size,
                Sort.by("checklist.id").ascending()
                        .and(Sort.by("displayOrder").ascending())
                        .and(Sort.by("id").ascending()));
        Page<InspectionChecklistItem> result = items.search(checklistId, status, pageable);
        Map<Long, List<InspectionChecklistItemReason>> reasonsByItem = loadReasons(result.getContent());
        return result.map(item -> toResponse(
                item, reasonsByItem.getOrDefault(item.getId(), List.of())));
    }

    @Transactional(readOnly = true)
    public InspectionChecklistItemResponseDTO get(Long id) {
        InspectionChecklistItem item = items.findDetailedById(id)
                .orElseThrow(() -> notFound("Inspection checklist item not found."));
        return toResponse(item, reasons.findByChecklistItemIds(List.of(id)));
    }

    @Transactional(readOnly = true)
    public List<InspectionChecklistItemResponseDTO> listByChecklistId(
            Long checklistId, String status) {
        if (!checklists.existsById(checklistId)) {
            throw notFound("Inspection checklist not found.");
        }
        List<InspectionChecklistItem> checklistItems =
                items.findAllByChecklistId(checklistId, status);
        Map<Long, List<InspectionChecklistItemReason>> reasonsByItem = loadReasons(checklistItems);
        return checklistItems.stream()
                .map(item -> toResponse(item, reasonsByItem.getOrDefault(item.getId(), List.of())))
                .toList();
    }

    @Transactional
    public InspectionChecklistItemResponseDTO update(
            Long id, InspectionChecklistItemRequestDTO request) {
        InspectionChecklistItem item = items.findForUpdate(id)
                .orElseThrow(() -> notFound("Inspection checklist item not found."));
        if (!item.getChecklist().getId().equals(request.getChecklistId())) {
            throw badRequest("Checklist item parent cannot be changed through this API.");
        }
        String name = request.getCheckName().trim();
        if (items.existsByChecklist_IdAndCheckNameIgnoreCaseAndIdNot(
                request.getChecklistId(), name, id)) {
            throw conflict("A checklist item with this name already exists in the checklist.");
        }
        apply(item, request);
        item = items.saveAndFlush(item);
        if (request.getReasons() != null) replaceReasons(item, request.getReasons());
        return toResponse(item, reasons.findByChecklistItemIds(List.of(id)));
    }

    private Map<Long, List<InspectionChecklistItemReason>> loadReasons(
            List<InspectionChecklistItem> checklistItems) {
        if (checklistItems.isEmpty()) return Map.of();
        List<Long> ids = checklistItems.stream().map(InspectionChecklistItem::getId).toList();
        return reasons.findByChecklistItemIds(ids).stream()
                .collect(Collectors.groupingBy(
                        reason -> reason.getChecklistItem().getId(),
                        java.util.LinkedHashMap::new,
                        Collectors.toList()));
    }

    private InspectionChecklistItemResponseDTO toResponse(
            InspectionChecklistItem item, List<InspectionChecklistItemReason> itemReasons) {
        itemReasons = itemReasons.stream().filter(InspectionChecklistItemReason::isActive).toList();
        List<String> options = itemReasons.stream()
                .filter(reason -> !reason.isMeasurable())
                .map(InspectionChecklistItemReason::getReason).toList();
        List<InspectionChecklistItemReason> measurable = itemReasons.stream()
                .filter(InspectionChecklistItemReason::isMeasurable).toList();
        return new InspectionChecklistItemResponseDTO(
                item.getId(), item.getChecklist().getId(), item.getChecklist().getName(),
                item.getCheckName(), item.getDescription(), item.getDisplayOrder(),
                item.isRequired(), options,
                measurable.stream().map(InspectionChecklistItemReason::getReason).toList(),
                measurable.stream().map(InspectionChecklistItemReason::getUnits).toList(),
                itemReasons.stream().map(r -> new com.Project.ProjectC.model.InspectionChecklistItemReasonResponseDTO(
                        r.getId(), r.getReason(), r.isMeasurable(), r.getUnits())).toList(),
                item.getStatus(), item.getCreatedAt(), item.getUpdatedAt());
    }

    private void replaceReasons(InspectionChecklistItem item,
            List<com.Project.ProjectC.model.InspectionChecklistItemReasonRequestDTO> requested) {
        List<InspectionChecklistItemReason> existing = reasons.findByChecklistItemIds(List.of(item.getId()));
        Set<Long> retained = new HashSet<>();
        for (var input : requested == null ? List.<com.Project.ProjectC.model.InspectionChecklistItemReasonRequestDTO>of() : requested) {
            InspectionChecklistItemReason row;
            if (input.id() != null) {
                row = existing.stream().filter(candidate -> input.id().equals(candidate.getId()))
                        .findFirst().orElseThrow(() -> badRequest("Reason does not belong to this checklist item."));
            } else {
                row = existing.stream()
                        .filter(candidate -> !retained.contains(candidate.getId())
                                && candidate.getReason().equalsIgnoreCase(input.reason().trim()))
                        .findFirst().orElseGet(InspectionChecklistItemReason::new);
            }
            if (row.getId() != null && !retained.add(row.getId())) {
                throw badRequest("The same reason cannot be submitted twice.");
            }
            row.setChecklistItem(item);
            row.setReason(input.reason().trim());
            row.setMeasurable(input.measurable());
            row.setUnits(input.measurable() && input.units() != null ? input.units().trim() : null);
            row.setActive(true);
            reasons.save(row);
        }
        for (InspectionChecklistItemReason row : existing) {
            if (retained.contains(row.getId())) continue;
            if (measurements.existsByChecklistItemReason_Id(row.getId())) {
                row.setActive(false);
                reasons.save(row);
            } else {
                reasons.delete(row);
            }
        }
    }

    private InspectionChecklist activeChecklist(Long id) {
        InspectionChecklist checklist = checklists.findDetailedById(id)
                .orElseThrow(() -> notFound("Inspection checklist not found."));
        if (!"active".equals(checklist.getStatus())) {
            throw badRequest("Inspection checklist must be active.");
        }
        return checklist;
    }

    private void apply(InspectionChecklistItem item, InspectionChecklistItemRequestDTO request) {
        item.setCheckName(request.getCheckName().trim());
        item.setDescription(clean(request.getDescription()));
        item.setDisplayOrder(request.getDisplayOrder());
        item.setRequired(request.getRequired());
        if (request.getStatus() != null) item.setStatus(request.getStatus());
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

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
