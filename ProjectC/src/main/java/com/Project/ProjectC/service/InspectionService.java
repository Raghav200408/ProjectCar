package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.Inspections;
import com.Project.ProjectC.model.InspectionChecklistWithItemsResponseDTO;
import com.Project.ProjectC.repository.InspectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InspectionService {
    private final InspectionRepository inspection;
    public ResponseEntity<InspectionChecklistWithItemsResponseDTO> getChecklist(Long id)
    {
        Inspections insp =  inspection.findById(id).orElseThrow(()->badRequest("Incorrect id provided"));


    }
    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
