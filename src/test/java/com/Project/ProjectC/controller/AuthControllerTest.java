package com.Project.ProjectC.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.Project.ProjectC.config.SecurityConfig;
import com.Project.ProjectC.entity.Role;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.model.LoginResponseDTO;
import com.Project.ProjectC.model.UserResponseDTO;
import com.Project.ProjectC.repository.BookingAssignmentRepository;
import com.Project.ProjectC.repository.BookingRepository;
import com.Project.ProjectC.repository.UserRepository;
import com.Project.ProjectC.repository.VehicleRepository;
import com.Project.ProjectC.security.AccessRules;
import com.Project.ProjectC.security.jwt.JwtUtil;
import com.Project.ProjectC.security.service.CustomUserDetailsService;
import com.Project.ProjectC.service.AuthService;
import com.Project.ProjectC.service.PasswordService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(
        controllers = AuthController.class,
        properties = "jwt.secret=test-only-secret-for-projectcar-0123456789")
@Import({SecurityConfig.class, AccessRules.class, JwtUtil.class, CustomUserDetailsService.class})
class AuthControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean VehicleRepository vehicleRecords;
    @MockitoBean BookingRepository bookingRecords;
    @MockitoBean BookingAssignmentRepository assignmentRecords;
    @MockitoBean AuthService service;
    @MockitoBean com.Project.ProjectC.service.RegistrationVerificationService registration;

    @Test
    void customersCanStartRegistrationWithoutLogin() throws Exception {
        mvc.perform(
                        post("/api/auth/register/start")
                                .contentType("application/json")
                                .content(
                                        """
            {"firstName":"Arun","email":"a@example.com","password":"Password@123","phone":"9876543210"}
            """))
                .andExpect(status().isAccepted());
        verify(registration).send(any());
    }

    @MockitoBean PasswordService passwordService;
    @MockitoBean UserRepository users;
    @Autowired JwtUtil jwtUtil;

    private static final String LOGIN =
            """
            {"email":"owner@example.com","password":"Password@123"}
            """;

    @Test
    void anonymousLoginReturnsTokenAndProfileWithoutPasswordOrSession() throws Exception {
        Role role = new Role();
        role.setName("manager");
        User user = new User();
        user.setId(42L);
        user.setFirstName("Raghav");
        user.setEmail("owner@example.com");
        user.setRole(role);
        user.setPassword("secret-hash");
        String token = jwtUtil.generateToken(user.getEmail(), "ROLE_MANAGER", user.getId());
        when(service.login(any())).thenReturn(new LoginResponseDTO(user, token));

        mvc.perform(post("/api/auth/login").contentType("application/json").content(LOGIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(42))
                .andExpect(jsonPath("$.role").value("manager"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.token").value(token))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(header().doesNotExist("Set-Cookie"));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "{}",
                "{\"email\":\"bad\",\"password\":\"Password@123\"}",
                "{\"email\":\"owner@example.com\",\"password\":\"\"}"
            })
    void invalidRequestsReturnBadRequest(String body) throws Exception {
        mvc.perform(post("/api/auth/login").contentType("application/json").content(body))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void overlongUtf8PasswordIsRejected() throws Exception {
        String body = LOGIN.replace("Password@123", "é".repeat(37));
        mvc.perform(post("/api/auth/login").contentType("application/json").content(body))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void invalidCredentialsReturnUnauthorizedRatherThanForbidden() throws Exception {
        when(service.login(any()))
                .thenThrow(
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED, "Invalid email or password."));
        mvc.perform(post("/api/auth/login").contentType("application/json").content(LOGIN))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password."));
    }

    private User storedUser() {
        Role role = new Role();
        role.setName("customer");
        User user = new User();
        user.setId(42L);
        user.setEmail("owner@example.com");
        user.setPassword("stored-password-hash");
        user.setRole(role);
        when(users.findByEmailIgnoreCaseAndDeletedAtIsNull(user.getEmail()))
                .thenReturn(Optional.of(user));
        return user;
    }

    @Test
    void bearerTokenAuthenticatesProfileRequest() throws Exception {
        User user = storedUser();
        when(service.currentUser(any())).thenReturn(new UserResponseDTO(user));
        String token = jwtUtil.generateToken(user.getEmail(), "ROLE_CUSTOMER", user.getId());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(header().doesNotExist("Set-Cookie"));
    }

    @Test
    void missingTokenReturns401() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"broken-token", "", "a.b.c"})
    void malformedBearerTokenReturns401(String token) throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"inactive", "suspended"})
    void accountDisabledAfterLoginCannotUseToken(String status) throws Exception {
        User user = storedUser();
        String token = jwtUtil.generateToken(user.getEmail(), "ROLE_CUSTOMER", user.getId());
        user.setStatus(status);
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void tokenCannotAccessNewUserWithReusedEmail() throws Exception {
        User user = storedUser();
        String token = jwtUtil.generateToken(user.getEmail(), "ROLE_CUSTOMER", 1L);
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void deletedUserCannotUseToken() throws Exception {
        String token = jwtUtil.generateToken("deleted@example.com", "ROLE_CUSTOMER", 42L);
        when(users.findByEmailIgnoreCaseAndDeletedAtIsNull("deleted@example.com"))
                .thenReturn(Optional.empty());
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void expiredAndForeignTokensReturn401() throws Exception {
        var key =
                io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                        "test-only-secret-for-projectcar-0123456789"
                                .getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String expired =
                io.jsonwebtoken.Jwts.builder()
                        .issuer("projectcar")
                        .subject("owner@example.com")
                        .claim("userId", 42L)
                        .claim("role", "ROLE_CUSTOMER")
                        .issuedAt(new java.util.Date(0))
                        .expiration(new java.util.Date(1000))
                        .signWith(key)
                        .compact();
        String foreign =
                new JwtUtil("different-secret-for-projectcar-9876543210", 3600000)
                        .generateToken("owner@example.com", "ROLE_CUSTOMER", 42L);
        for (String token : new String[] {expired, foreign}) {
            mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                    .andExpect(status().isUnauthorized());
        }
        verifyNoInteractions(service, users);
    }
}
