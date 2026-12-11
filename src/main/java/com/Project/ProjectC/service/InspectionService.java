package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Inspections;
import com.Project.ProjectC.entity.InspectionChecklist;
import com.Project.ProjectC.entity.InspectionChecklistItem;
import com.Project.ProjectC.entity.InspectionChecklistItemReason;
import com.Project.ProjectC.model.InspectionChecklistItemDefinitionDTO;
import com.Project.ProjectC.model.InspectionChecklistItemMeasurementDTO;
import com.Project.ProjectC.model.InspectionChecklistItemOptionDTO;
import com.Project.ProjectC.model.InspectionDefinitionResponseDTO;
import com.Project.ProjectC.model.InspectionSummaryResponseDTO;
import com.Project.ProjectC.repository.InspectionRepository;
import com.Project.ProjectC.repository.InspectionChecklistRepository;
import com.Project.ProjectC.repository.InspectionChecklistItemRepository;
import com.Project.ProjectC.repository.InspectionChecklistItemReasonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InspectionService {
    private final InspectionRepository inspections;
    private final InspectionChecklistRepository checklists;
    private final InspectionChecklistItemRepository checklistItems;
    private final InspectionChecklistItemReasonRepository reasons;

    @Transactional(readOnly = true)
    public List<InspectionSummaryResponseDTO> getAllInspections() {
        return inspections.findAll().stream()
                .sorted((left, right) -> left.getId().compareTo(right.getId()))
                .map(inspection -> new InspectionSummaryResponseDTO(
                        inspection.getId(), inspection.getName(), inspection.getType()))
                .toList();
    }

    @Transactional(readOnly = true)
    public InspectionDefinitionResponseDTO getInspection(Long id) {
        Inspections inspection = inspections.findById(id)
                .orElseThrow(() -> notFound("Inspection not found."));

        List<InspectionChecklist> activeChecklists =
                checklists.findActiveByInspectionId(inspection.getId());
        Map<String, Map<String, InspectionChecklistItemDefinitionDTO>> response =
                new LinkedHashMap<>();

        if (activeChecklists.isEmpty()) {
            return new InspectionDefinitionResponseDTO(response);
        }

        List<Long> checklistIds = activeChecklists.stream()
                .map(InspectionChecklist::getId)
                .toList();
        List<InspectionChecklistItem> activeItems =
                checklistItems.findActiveByChecklistIds(checklistIds);

        Map<Long, List<InspectionChecklistItemReason>> reasonsByItemId = new LinkedHashMap<>();
        if (!activeItems.isEmpty()) {
            List<Long> itemIds = activeItems.stream()
                    .map(InspectionChecklistItem::getId)
                    .toList();
            for (InspectionChecklistItemReason reason : reasons.findByChecklistItemIds(itemIds)) {
                if (!reason.isActive()) continue;
                reasonsByItemId.computeIfAbsent(
                        reason.getChecklistItem().getId(), ignored -> new ArrayList<>()).add(reason);
            }
        }

        Map<Long, InspectionChecklist> checklistById = new LinkedHashMap<>();
        for (InspectionChecklist checklist : activeChecklists) {
            if (response.putIfAbsent(checklist.getName(), new LinkedHashMap<>()) != null) {
                throw conflict("Checklist names must be unique within an inspection.");
            }
            checklistById.put(checklist.getId(), checklist);
        }

        for (InspectionChecklistItem item : activeItems) {
            InspectionChecklist checklist = checklistById.get(item.getChecklist().getId());
            Map<String, InspectionChecklistItemDefinitionDTO> itemsByName =
                    response.get(checklist.getName());
            if (itemsByName.containsKey(item.getCheckName())) {
                throw conflict("Checklist item names must be unique within a checklist.");
            }
            itemsByName.put(
                    item.getCheckName(),
                    definitionFor(
                            checklist.getId(),
                            item.getId(),
                            reasonsByItemId.getOrDefault(item.getId(), List.of())));
        }

        return new InspectionDefinitionResponseDTO(response);
    }

    private InspectionChecklistItemDefinitionDTO definitionFor(
            Long checklistId,
            Long checklistItemId,
            List<InspectionChecklistItemReason> itemReasons) {
        List<InspectionChecklistItemOptionDTO> options = new ArrayList<>();
        List<InspectionChecklistItemMeasurementDTO> measurable = new ArrayList<>();

        for (InspectionChecklistItemReason reason : itemReasons) {
            if (reason.isMeasurable()) {
                measurable.add(new InspectionChecklistItemMeasurementDTO(
                        reason.getId(), reason.getReason(), reason.getUnits()));
            } else {
                options.add(new InspectionChecklistItemOptionDTO(
                        reason.getId(), reason.getReason()));
            }
        }
        return new InspectionChecklistItemDefinitionDTO(
                checklistId, checklistItemId, options, measurable);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
