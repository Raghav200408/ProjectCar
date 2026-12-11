package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.InspectionMediaDTO;
import com.Project.ProjectC.model.MediaUploadSignatureDTO;
import com.Project.ProjectC.model.MediaUploadSignatureRequestDTO;
import com.Project.ProjectC.model.RegisterMediaRequestDTO;
import com.Project.ProjectC.security.service.CustomUserDetails;
import com.Project.ProjectC.service.InspectionMediaService;
import com.Project.ProjectC.service.InspectionMediaService.Actor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class InspectionMediaController {
    private final InspectionMediaService service;

    @PostMapping("/api/bookings/{bookingId}/inspection-media/upload-signature")
    public MediaUploadSignatureDTO signUpload(
            @PathVariable @Positive Long bookingId,
            @Valid @RequestBody MediaUploadSignatureRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return service.signUpload(bookingId, request.checklistItemId(), actor(principal));
    }

    @PostMapping("/api/bookings/{bookingId}/inspection-media")
    public ResponseEntity<InspectionMediaDTO> register(
            @PathVariable @Positive Long bookingId,
            @Valid @RequestBody RegisterMediaRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(bookingId, request, actor(principal)));
    }

    @GetMapping("/api/bookings/{bookingId}/inspection-media")
    public List<InspectionMediaDTO> list(
            @PathVariable @Positive Long bookingId, @AuthenticationPrincipal CustomUserDetails principal) {
        return service.list(bookingId, actor(principal));
    }

    @DeleteMapping("/api/inspection-media/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable @Positive Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        service.delete(id, actor(principal));
        return ResponseEntity.noContent().build();
    }

    private static Actor actor(CustomUserDetails principal) {
        String role = principal.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(name -> name.startsWith("ROLE_"))
                .map(name -> name.substring(5).toLowerCase(Locale.ROOT))
                .findFirst()
                .orElse("");
        return new Actor(principal.getUserId(), role);
    }
}
