package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.BookingPartResponseDTO;
import com.Project.ProjectC.model.BookingPartOptionDTO;
import com.Project.ProjectC.model.BookingPartsRequestDTO;
import com.Project.ProjectC.model.BookingPartStatusRequestDTO;
import com.Project.ProjectC.model.BookingPartWorkStatusRequestDTO;
import com.Project.ProjectC.model.BookingPartApprovalRequestDTO;
import com.Project.ProjectC.security.service.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.Project.ProjectC.service.BookingPartService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookingParts")
@RequiredArgsConstructor
public class BookingPartController {
    private final BookingPartService service;

    @GetMapping("/options")
    public List<BookingPartOptionDTO> listOptions() {
        return service.listOptions();
    }

    @GetMapping
    public List<BookingPartResponseDTO> listBookingParts(@RequestParam @Positive Long bookingId,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return service.listBookingParts(bookingId, principal);
    }

    @PostMapping
    public ResponseEntity<List<BookingPartResponseDTO>> addParts(
            @Valid @RequestBody BookingPartsRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addParts(request));
    }

    @PutMapping("/{id}/status")
    public BookingPartResponseDTO updateStatus(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BookingPartStatusRequestDTO request) {
        return service.updateStatus(id, request.status());
    }

    @PutMapping("/{id}/work-status")
    public BookingPartResponseDTO updateWorkStatus(
            @PathVariable @Positive Long id,
            @Valid @RequestBody BookingPartWorkStatusRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return service.updateWorkStatus(id, request, principal);
    }

    @PutMapping("/{id}/approval")
    public BookingPartResponseDTO decideApproval(@PathVariable @Positive Long id,
            @Valid @RequestBody BookingPartApprovalRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return service.decideApproval(id, request.decision(), principal);
    }
}
