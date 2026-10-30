package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.BookingInspectionResultRequestDTO;
import com.Project.ProjectC.model.BookingInspectionResultResponseDTO;
import com.Project.ProjectC.service.BookingInspectionResultService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookingInspectionResults")
@RequiredArgsConstructor
public class BookingInspectionResultController {
    private final BookingInspectionResultService service;

    @PostMapping
    public ResponseEntity<BookingInspectionResultResponseDTO> create(
            @Valid @RequestBody BookingInspectionResultRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public Page<BookingInspectionResultResponseDTO> list(
            @RequestParam(required = false) @Positive Long bookingInspectionId,
            @RequestParam(required = false) @Positive Long checklistItemId,
            @RequestParam(required = false)
                    @Pattern(
                            regexp =
                                    "not_checked|good|attention_required|critical|not_applicable")
                    String result,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(bookingInspectionId, checklistItemId, result, page, size);
    }

    @GetMapping("/{id}")
    public BookingInspectionResultResponseDTO get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public BookingInspectionResultResponseDTO update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BookingInspectionResultRequestDTO request) {
        return service.update(id, request);
    }
}
