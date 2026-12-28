package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.*;
import com.Project.ProjectC.security.AccessRules;
import com.Project.ProjectC.security.service.CustomUserDetails;
import com.Project.ProjectC.service.BookingProgressService;
import com.Project.ProjectC.service.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private static final String STATUS =
            "(requested|confirmed|assigned|in_progress|paused|waiting_for_parts|all_parts_arrived"
                    + "|completed|ready_for_pickup|cancelled|rejected|rescheduled)";

    private final BookingService service;
    private final BookingProgressService progressService;

    @GetMapping("/{id}/progress")
    public BookingProgressService.ProgressSnapshot getProgress(
            @PathVariable @Positive Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        return progressService.getProgress(id, principal);
    }

    @PostMapping
    public ResponseEntity<List<BookingResponseDTO>> createBooking(
            @Valid @RequestBody BookingRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        AccessRules.requireOwnCustomerId(request.getCustomerId());
        if (!isManager(principal)) {
            // Customers can only ask for a booking. Staff set these.
            request.setStatus("requested");
            request.setManagerNotes(null);
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createBookings(request, !isManager(principal)));
    }

    /** Only a signed-in manager may book outside the customer 30-day window. */
    private static boolean isManager(CustomUserDetails principal) {
        return principal != null
                && principal.getAuthorities().stream()
                        .anyMatch(authority -> "ROLE_MANAGER".equals(authority.getAuthority()));
    }

    @GetMapping
    public Page<BookingListItemDTO> listBookings(
            @RequestParam(required = false) @Positive Long customerId,
            @RequestParam(required = false) @Positive Long vehicleId,
            @RequestParam(required = false) @Positive Long serviceCatalogId,
            @RequestParam(required = false) @Positive Long serviceId,
            @RequestParam(required = false) @Pattern(regexp = STATUS + "(," + STATUS + ")*")
                    String status,
            @RequestParam(required = false) @Pattern(regexp = "today|upcoming|overdue") String dateView,
            @RequestParam(required = false) @Size(max = 100) String query,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.listBookings(
                customerId, vehicleId, serviceCatalogId, serviceId, status, dateView, query, page, size);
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
    public BookingResponseDTO rescheduleBooking(
            @PathVariable @Positive Long id,
            @Valid @RequestBody RescheduleBookingRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return service.rescheduleBooking(id, request, principal);
    }

    @PutMapping("/{id}")
    public BookingResponseDTO updateBooking(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BookingRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        AccessRules.requireOwnCustomerId(request.getCustomerId());
        if (!isManager(principal)) restrictToCustomerChanges(id, request);
        return service.updateBooking(id, request, !isManager(principal));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<String> updateBookingDetails(
            @PathVariable @Positive Long id,
            @Valid @RequestBody TechnicianBookingStatusUpdate req,
            @AuthenticationPrincipal CustomUserDetails principal) {
        if (AccessRules.callerIsCustomer() && !"cancelled".equals(req.status())) {
            throw new AccessDeniedException("Customers can only cancel a booking.");
        }
        return service.updateStatus(id, req.status(), req.reason(), principal);
    }

    /** Customers can edit their request, but not its price, staff notes or progress. */
    private void restrictToCustomerChanges(Long id, BookingRequestDTO request) {
        BookingResponseDTO current = service.getBooking(id);
        boolean statusChanged =
                request.getStatus() != null && !request.getStatus().equals(current.getStatus());
        boolean addsServices = request.getItems() != null && !request.getItems().isEmpty();
        if (addsServices || statusChanged) {
            throw new AccessDeniedException("Only staff can make this change.");
        }
        request.setBookingPrice(null);
        request.setCurrency(null);
        request.setManagerNotes(current.getManagerNotes());
    }
}
