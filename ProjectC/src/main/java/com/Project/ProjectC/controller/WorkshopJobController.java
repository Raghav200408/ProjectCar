package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.WorkshopJobResponseDTO;
import com.Project.ProjectC.model.CreateWorkshopJobRequestDTO;
import com.Project.ProjectC.model.QualityReviewRequestDTO;
import jakarta.validation.Valid;
import org.springframework.http.*;
import com.Project.ProjectC.service.WorkshopJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.Project.ProjectC.security.service.CustomUserDetails;

@RestController
@RequestMapping("/api/workshopJobs")
@RequiredArgsConstructor
public class WorkshopJobController {
    private final WorkshopJobService service;
    @PostMapping("/{id}/qualityReview")
    public WorkshopJobService.Details qualityReview(@PathVariable Long id,
            @Valid @RequestBody QualityReviewRequestDTO request, @AuthenticationPrincipal CustomUserDetails principal) {
        return service.reviewQuality(id, request, principal.getUserId(), principal.getUsername());
    }
    @GetMapping("/eligibleBookings")
    public Page<WorkshopJobService.EligibleBooking> eligibleBookings(@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.eligibleBookings(search, page, size);
    }
    @PostMapping
    public ResponseEntity<WorkshopJobResponseDTO> create(@Valid @RequestBody CreateWorkshopJobRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request, principal.getUserId(), principal.getUsername()));
    }
    @GetMapping("/{id}")
    public WorkshopJobService.Details details(@PathVariable Long id) { return service.details(id); }
    @GetMapping("/{id}/events")
    public Page<WorkshopJobService.Event> events(@PathVariable Long id,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.events(id, page, size);
    }
    @GetMapping("/board")
    public List<WorkshopJobService.Column> board(@RequestParam(defaultValue = "10") int size) {
        return service.board(size);
    }
    @GetMapping
    public Page<WorkshopJobResponseDTO> list(@RequestParam String stage,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return service.list(stage, page, size);
    }
}
