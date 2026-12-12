package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.*;
import com.Project.ProjectC.security.service.CustomUserDetails;
import com.Project.ProjectC.service.AttendanceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Manager only (SecurityConfig). */
@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    private final AttendanceService service;

    @GetMapping
    public AttendanceSheetDTO sheet(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.sheet(from, to);
    }

    @GetMapping("/summary")
    public AttendanceSummaryDTO summary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.summary(from, to);
    }

    @PutMapping("/{technicianProfileId}/{date}")
    public AttendanceMarkResultDTO mark(
            @PathVariable @Positive Long technicianProfileId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Valid @RequestBody AttendanceMarkRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return service.mark(technicianProfileId, date, request, principal.getUserId());
    }

    @DeleteMapping("/{technicianProfileId}/{date}")
    public ResponseEntity<Void> clear(
            @PathVariable @Positive Long technicianProfileId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        service.clear(technicianProfileId, date);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{technicianProfileId}/{date}/jobs")
    public List<AttendanceJobDTO> jobs(
            @PathVariable @Positive Long technicianProfileId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.openJobs(technicianProfileId, date);
    }

    @PostMapping("/mark-all-present")
    public MarkAllPresentResultDTO markAllPresent(
            @Valid @RequestBody MarkAllPresentRequestDTO request, @AuthenticationPrincipal CustomUserDetails principal) {
        return service.markAllPresent(request.date(), principal.getUserId());
    }
}
