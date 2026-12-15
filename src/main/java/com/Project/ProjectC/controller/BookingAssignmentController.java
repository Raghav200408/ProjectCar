package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.BookingAssignmentRequestDTO;
import com.Project.ProjectC.model.BookingAssignmentResponseDTO;
import com.Project.ProjectC.model.BookingAssignmentsResponse;
import com.Project.ProjectC.model.JobHistoryResponseDTO;
import com.Project.ProjectC.service.BookingAssignmentService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.Project.ProjectC.security.service.CustomUserDetails;

import java.util.List;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/bookingAssignments")
@RequiredArgsConstructor
public class BookingAssignmentController {
    private final BookingAssignmentService service;

    @PostMapping
    public ResponseEntity<BookingAssignmentResponseDTO> createAssignment(
            @Valid @RequestBody BookingAssignmentRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createAssignment(request, principal.getUserId(), principal.getUsername()));
    }

    @GetMapping
    public Page<BookingAssignmentResponseDTO> listAssignments(
            @RequestParam(required = false) @Positive Long bookingId,
            @RequestParam(required = false) @Positive Long technicianProfileId,
            @RequestParam(required = false) @Positive Long managerProfileId,
            @RequestParam(required = false)
                    @Pattern(
                            regexp = "assigned|accepted|rejected|in_progress|paused|completed|cancelled")
                    String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.listAssignments(
                bookingId, technicianProfileId, managerProfileId, status, page, size);
    }

    @GetMapping("/technician/{id}")
    public List<BookingAssignmentsResponse> getAssignments(
            @PathVariable @Positive Long id,
            @RequestParam(defaultValue = "false") boolean includeAllDates) {
        return service.getAssignments(id, includeAllDates);
    }

    @GetMapping("/history")
    public Page<JobHistoryResponseDTO> getJobHistory(
            @RequestParam @Positive Long technicianProfileId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false)
                    @Pattern(regexp = "(?i)assigned|accepted|rejected|in[_ ]progress|paused|completed|cancelled") String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "100") @Min(1) @Max(100) int size) {
        return service.getJobHistory(technicianProfileId, from, to, status, page, size);
    }

    @GetMapping("/{id}")
    public BookingAssignmentResponseDTO getAssignment(@PathVariable @Positive Long id) {
        return service.getAssignment(id);
    }

    @PutMapping("/{id}")
    public BookingAssignmentResponseDTO updateAssignment(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BookingAssignmentRequestDTO request) {
        return service.updateAssignment(id, request);
    }
}
