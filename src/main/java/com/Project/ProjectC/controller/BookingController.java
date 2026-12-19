package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.*;
import com.Project.ProjectC.service.BookingService;
import com.Project.ProjectC.service.BookingProgressService;
import com.Project.ProjectC.security.service.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.Project.ProjectC.security.service.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService service;
    private final BookingProgressService progressService;

    @GetMapping("/{id}/progress")
    public BookingProgressService.ProgressSnapshot getProgress(
            @PathVariable @Positive Long id,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return progressService.getProgress(id, principal);
    }

    @PostMapping
    public ResponseEntity<List<BookingResponseDTO>> createBooking(
            @Valid @RequestBody BookingRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createBookings(request, !isManager(principal)));
    }

    /** Only a signed-in manager may book outside the customer 30-day window. */
    private static boolean isManager(CustomUserDetails principal) {
        return principal != null && principal.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_MANAGER".equals(authority.getAuthority()));
    }

    @GetMapping
    public Page<BookingResponseDTO> listBookings(
            @RequestParam(required = false) @Positive Long customerId,
            @RequestParam(required = false) @Positive Long vehicleId,
            @RequestParam(required = false) @Positive Long serviceCatalogId,
            @RequestParam(required = false) @Positive Long serviceId,
            @RequestParam(required = false)
                    @Pattern(
                            regexp =
                                    "requested|confirmed|assigned|in_progress|paused|waiting_for_parts|all_parts_arrived|completed|ready_for_pickup|cancelled|rejected|rescheduled")
                    String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.listBookings(
                customerId,
                vehicleId,
                serviceCatalogId,
                serviceId,
                status,
                page,
                size);
    }

    @GetMapping("/{id}")
    public BookingResponseDTO getBooking(@PathVariable @Positive Long id) {
        return service.getBooking(id);
    }

    @GetMapping("/{id}/details")
    public BookingDetailsResponseDTO getBookingDetails(
            @PathVariable @Positive Long id,
            @RequestParam(required = false) @Positive Long assignmentId) {
        return service.getBookingDetails(id, assignmentId);
    }

    @PutMapping("/{id}/reschedule")
    public BookingResponseDTO rescheduleBooking(@PathVariable @Positive Long id,
            @Valid @RequestBody RescheduleBookingRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return service.rescheduleBooking(id, request, principal);
    }

    @PutMapping("/{id}")
    public BookingResponseDTO updateBooking(
            @PathVariable @Positive Long id, @Valid @RequestBody BookingRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return service.updateBooking(id, request, !isManager(principal));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<String> updateBookingDetails(
            @PathVariable @Positive Long id,
            @Valid @RequestBody TechnicianBookingStatusUpdate req,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return service.updateStatus(id, req.status(), req.reason(), principal);
    }
}
