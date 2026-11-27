package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.InspectionDefinitionResponseDTO;
import com.Project.ProjectC.model.InspectionSummaryResponseDTO;
import com.Project.ProjectC.service.InspectionService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController()
@RequestMapping("/api/inspections")
@RequiredArgsConstructor
public class InspectionController {
    private final InspectionService service;

    @GetMapping
    public List<InspectionSummaryResponseDTO> getAllInspections() {
        return service.getAllInspections();
    }

    @GetMapping("/{id}")
    public InspectionDefinitionResponseDTO getInspection(@PathVariable @Positive Long id) {
        return service.getInspection(id);
    }
}
