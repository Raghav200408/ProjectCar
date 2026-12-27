package com.Project.ProjectC.controller;

import com.Project.ProjectC.model.ChangePasswordRequestDTO;
import com.Project.ProjectC.model.ForgotPasswordRequestDTO;
import com.Project.ProjectC.model.GoogleLoginRequestDTO;
import com.Project.ProjectC.model.LoginRequestDTO;
import com.Project.ProjectC.model.LoginResponseDTO;
import com.Project.ProjectC.model.ResetPasswordRequestDTO;
import com.Project.ProjectC.model.UserResponseDTO;
import com.Project.ProjectC.security.service.CustomUserDetails;
import com.Project.ProjectC.service.AuthService;
import com.Project.ProjectC.service.PasswordService;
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
    private final com.Project.ProjectC.service.RegistrationVerificationService
            registrationVerification;

    public record NewEmail(
            @jakarta.validation.constraints.Email @jakarta.validation.constraints.NotBlank
                    String email) {}

    @PostMapping("/email-change/start")
    public ResponseEntity<Void> startEmailChange(
            @AuthenticationPrincipal CustomUserDetails user, @Valid @RequestBody NewEmail request) {
        registrationVerification.sendEmailChange(user.getUserId(), request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/email-change/verify")
    public UserResponseDTO verifyEmailChange(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody VerifyRegistration request) {
        return registrationVerification.verifyEmailChange(user.getUserId(), request.code());
    }

    @PostMapping("/register/start")
    public ResponseEntity<Void> startRegistration(
            @Valid @RequestBody com.Project.ProjectC.model.CustomerRegisterRequestDTO request) {
        registrationVerification.send(request);
        return ResponseEntity.accepted().build();
    }

    public record VerifyRegistration(
            @jakarta.validation.constraints.Email @jakarta.validation.constraints.NotBlank
                    String email,
            @jakarta.validation.constraints.Pattern(regexp = "[0-9]{6}")
                    @jakarta.validation.constraints.NotNull
                    String code) {}

    @PostMapping("/register/verify")
    public com.Project.ProjectC.model.UserResponseDTO verifyRegistration(
            @Valid @RequestBody VerifyRegistration request) {
        return registrationVerification.verify(request.email(), request.code());
    }

    private final AuthService authService;
    private final PasswordService passwordService;

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgot(@Valid @RequestBody ForgotPasswordRequestDTO request) {
        passwordService.requestReset(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> reset(@Valid @RequestBody ResetPasswordRequestDTO request) {
        passwordService.reset(request.token(), request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> change(
            @Valid @RequestBody ChangePasswordRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal) {
        passwordService.change(
                principal.getUserId(), request.currentPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/google")
    public ResponseEntity<LoginResponseDTO> google(
            @Valid @RequestBody GoogleLoginRequestDTO request) {
        return ResponseEntity.ok(authService.google(request.credential()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> currentUser(
            @AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(authService.currentUser(principal));
    }
}
