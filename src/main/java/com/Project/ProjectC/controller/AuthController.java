package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.LoginRequestDTO;
import com.Project.ProjectC.model.LoginResponseDTO;
import com.Project.ProjectC.model.GoogleLoginRequestDTO;
import com.Project.ProjectC.model.UserResponseDTO;
import com.Project.ProjectC.security.service.CustomUserDetails;
import com.Project.ProjectC.service.AuthService;
import com.Project.ProjectC.service.PasswordService;
import com.Project.ProjectC.model.ForgotPasswordRequestDTO;
import com.Project.ProjectC.model.ResetPasswordRequestDTO;
import com.Project.ProjectC.model.ChangePasswordRequestDTO;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final PasswordService passwordService;
    @PostMapping("/forgot-password") public ResponseEntity<Void> forgot(@Valid @RequestBody ForgotPasswordRequestDTO request){passwordService.requestReset(request.email());return ResponseEntity.accepted().build();}
    @PostMapping("/reset-password") public ResponseEntity<Void> reset(@Valid @RequestBody ResetPasswordRequestDTO request){passwordService.reset(request.token(),request.newPassword());return ResponseEntity.noContent().build();}
    @PostMapping("/change-password") public ResponseEntity<Void> change(@Valid @RequestBody ChangePasswordRequestDTO request,@AuthenticationPrincipal CustomUserDetails principal){passwordService.change(principal.getUserId(),request.currentPassword(),request.newPassword());return ResponseEntity.noContent().build();}

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/google")
    public ResponseEntity<LoginResponseDTO> google(@Valid @RequestBody GoogleLoginRequestDTO request) {
        return ResponseEntity.ok(authService.google(request.credential()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> currentUser(
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(authService.currentUser(principal));
    }
}
