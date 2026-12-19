package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.BookingInspectionRequestDTO;
import com.Project.ProjectC.model.BookingInspectionResponseDTO;
import com.Project.ProjectC.service.BookingInspectionService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookingInspections")
@RequiredArgsConstructor
public class BookingInspectionController {
    private final BookingInspectionService service;

    @PostMapping
    public ResponseEntity<BookingInspectionResponseDTO> create(
            @Valid @RequestBody BookingInspectionRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public Page<BookingInspectionResponseDTO> list(
            @RequestParam(required = false) @Positive Long bookingId,
            @RequestParam(required = false) @Positive Long checklistId,
            @RequestParam(required = false) @Positive Long technicianProfileId,
            @RequestParam(required = false)
                    @Pattern(regexp = "pending|in_progress|completed") String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(bookingId, checklistId, technicianProfileId, status, page, size);
    }

    @GetMapping("/{id}")
    public BookingInspectionResponseDTO get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public BookingInspectionResponseDTO update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BookingInspectionRequestDTO request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/result")
    public BookingInspectionResponseDTO updateResult(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ResultUpdate request) {
        return service.updateResult(id, request.result());
    }

    public record ResultUpdate(
            @NotNull @Pattern(regexp = "good|attention_required|critical|suggest_upgrade|urgent_upgrade|client_concern|not_applicable|done|replaced") String result) {}
}
