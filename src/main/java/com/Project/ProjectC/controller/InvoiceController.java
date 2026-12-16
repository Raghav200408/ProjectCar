 package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.InvoiceResponseDTO;
import com.Project.ProjectC.model.InvoiceUpdateRequestDTO;
import com.Project.ProjectC.security.service.CustomUserDetails;
import com.Project.ProjectC.service.InvoiceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {
    private final InvoiceService service;

    @PostMapping("/booking/{bookingId}")
    public ResponseEntity<InvoiceResponseDTO> draft(@PathVariable @Positive Long bookingId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.draftForBooking(bookingId));
    }

    @GetMapping("/booking/{bookingId}")
    public List<InvoiceResponseDTO> forBooking(@PathVariable @Positive Long bookingId) {
        return service.forBooking(bookingId);
    }

    @PostMapping("/booking/{bookingId}/new")
    public ResponseEntity<InvoiceResponseDTO> newDraft(@PathVariable @Positive Long bookingId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.newDraft(bookingId));
    }

    @PostMapping("/booking/{bookingId}/parts/{partId}")
    public InvoiceResponseDTO addApprovedPart(@PathVariable @Positive Long bookingId,
            @PathVariable @Positive Long partId) {
        return service.addApprovedPart(bookingId, partId);
    }

    @PutMapping("/{id}")
    public InvoiceResponseDTO save(@PathVariable @Positive Long id,
            @Valid @RequestBody InvoiceUpdateRequestDTO request) {
        return service.saveDraft(id, request.document());
    }

    @PostMapping("/{id}/finalize")
    public InvoiceResponseDTO finalizeInvoice(@PathVariable @Positive Long id) {
        return service.finalizeInvoice(id);
    }

    @GetMapping("/mine")
    public List<InvoiceResponseDTO> mine(@AuthenticationPrincipal CustomUserDetails user) {
        return service.mine(user.getUserId());
    }

    @GetMapping("/{id}")
    public InvoiceResponseDTO get(@PathVariable @Positive Long id,
            @AuthenticationPrincipal CustomUserDetails user) {
        boolean manager = user.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_MANAGER".equals(authority.getAuthority()));
        return service.get(id, user.getUserId(), manager);
    }
}
