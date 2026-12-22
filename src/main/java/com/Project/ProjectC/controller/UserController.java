package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.*;
import com.Project.ProjectC.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.server.ResponseStatusException;
import com.Project.ProjectC.security.service.CustomUserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/register/customer")
    public ResponseEntity<UserResponseDTO> registerCustomer(
            @Valid @RequestBody CustomerRegisterRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.registerCustomer(request));
    }

    @PostMapping("/register/manager")
    public ResponseEntity<UserResponseDTO> registerManager(
            @Valid @RequestBody ManagerRegisterRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.registerManager(request));
    }

    @PostMapping("/register/technician")
    public ResponseEntity<UserResponseDTO> registerTechnician(
            @Valid @RequestBody TechnicianRegisterRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.registerTechnician(request));
    }

    @GetMapping
    public Page<UserResponseDTO> listUsers(
            @RequestParam(required = false) @Pattern(regexp = "customer|technician|manager")
                    String role,
            @RequestParam(required = false) @Pattern(regexp = "active|inactive|suspended")
                    String status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return userService.listUsers(role, status, page, size);
    }

    @GetMapping("/{id}")
    public UserResponseDTO getUser(@PathVariable @Positive Long id) {
        return userService.getUser(id);
    }

    @PutMapping("/{id}")
    public UserResponseDTO updateUser(
            @PathVariable @Positive Long id, @Valid @RequestBody RegisterRequestDTO request) {
        return userService.updateUser(id, request);
    }

    @GetMapping("/{id}/manager-profile")
    public UserResponseDTO getManagerProfile(@PathVariable @Positive Long id) {
        return userService.getManagerProfile(id);
    }

    @PutMapping({"/{id}/manager-profile", "/manager/{id}"})
    public UserResponseDTO updateManagerProfile(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ManagerRegisterRequestDTO request,@AuthenticationPrincipal CustomUserDetails principal) {
        requireOwnerOrManager(id,principal);
        return userService.updateManagerProfile(id, request);
    }

    @GetMapping("/{id}/technician-profile")
    public UserResponseDTO getTechnicianProfile(@PathVariable @Positive Long id) {
        return userService.getTechnicianProfile(id);
    }

    @PutMapping({"/{id}/technician-profile", "/technician/{id}"})
    public UserResponseDTO updateTechnicianProfile(
            @PathVariable @Positive Long id,
            @Valid @RequestBody TechnicianRegisterRequestDTO request,@AuthenticationPrincipal CustomUserDetails principal) {
        requireOwnerOrManager(id,principal);
        return userService.updateTechnicianProfile(id, request);
    }

    @PutMapping("/customer/{id}")
    public UserResponseDTO updateCustomer(
            @PathVariable @Positive Long id,
            @Valid @RequestBody CustomerRegisterRequestDTO request,@AuthenticationPrincipal CustomUserDetails principal) {
        requireOwnerOrManager(id,principal);
        return userService.updateCustomer(id, request);
    }
    private void requireOwnerOrManager(Long id,CustomUserDetails principal){
        if(principal==null||(!id.equals(principal.getUserId())&&principal.getAuthorities().stream().noneMatch(a->"ROLE_MANAGER".equals(a.getAuthority()))))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You cannot update this account.");
    }
}
