package com.Project.ProjectC.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.Project.ProjectC.entity.Role;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.model.LoginRequestDTO;
import com.Project.ProjectC.repository.UserRepository;
import com.Project.ProjectC.repository.RoleRepository;
import com.Project.ProjectC.security.jwt.JwtUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.Optional;

class AuthServiceTest {
    private UserRepository users;
    private AuthService service;
    private BCryptPasswordEncoder encoder;
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        encoder = new BCryptPasswordEncoder(4);
        jwtUtil = new JwtUtil("test-only-secret-for-projectcar-0123456789", 3600000);
        service = new AuthService(users, encoder, jwtUtil, mock(RoleRepository.class));
    }

    private LoginRequestDTO request() {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("OWNER@Example.com");
        request.setPassword("Password@123");
        return request;
    }

    private User storedUser(String roleName) {
        Role role = new Role();
        role.setName(roleName);
        User user = new User();
        user.setId(42L);
        user.setFirstName("Raghav");
        user.setEmail("owner@example.com");
        user.setRole(role);
        user.setPassword(encoder.encode("Password@123"));
        when(users.findByEmailIgnoreCaseAndDeletedAtIsNull("owner@example.com"))
                .thenReturn(Optional.of(user));
        return user;
    }

    @ParameterizedTest
    @ValueSource(strings = {"customer", "technician", "manager"})
    void validCredentialsReturnProfileForEachRole(String role) {
        storedUser(role);
        var response = service.login(request());
        assertEquals(42L, response.getUserId());
        assertEquals("owner@example.com", response.getEmail());
        assertEquals(role, response.getRole());
        assertEquals("active", response.getStatus());
        assertEquals("Bearer", response.getTokenType());
        var claims = jwtUtil.extractClaims(response.getToken());
        assertEquals("owner@example.com", claims.getSubject());
        assertEquals(42L, claims.get("userId", Long.class));
        assertEquals("ROLE_" + role.toUpperCase(java.util.Locale.ROOT), claims.get("role"));
        verify(users, never()).save(any());
    }

    @Test
    void wrongPasswordIsRejected() {
        storedUser("customer");
        LoginRequestDTO request = request();
        request.setPassword("IncorrectPassword");
        assertUnauthorized(request);
    }

    @Test
    void unknownEmailIsRejectedWithSameMessage() {
        when(users.findByEmailIgnoreCaseAndDeletedAtIsNull("owner@example.com"))
                .thenReturn(Optional.empty());
        assertUnauthorized(request());
    }

    @ParameterizedTest
    @ValueSource(strings = {"inactive", "suspended"})
    void disabledAccountsAreRejected(String status) {
        storedUser("manager").setStatus(status);
        assertUnauthorized(request());
    }

    @Test
    void deletedAccountIsRejected() {
        storedUser("technician").setDeletedAt(OffsetDateTime.now());
        assertUnauthorized(request());
    }

    private void assertUnauthorized(LoginRequestDTO request) {
        ResponseStatusException exception =
                assertThrows(ResponseStatusException.class, () -> service.login(request));
        assertEquals(401, exception.getStatusCode().value());
        assertEquals("Invalid email or password.", exception.getReason());
    }
}
