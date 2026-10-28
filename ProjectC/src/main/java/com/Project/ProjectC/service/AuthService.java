package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.model.LoginRequestDTO;
import com.Project.ProjectC.model.LoginResponseDTO;
import com.Project.ProjectC.model.UserResponseDTO;
import com.Project.ProjectC.repository.UserRepository;
import com.Project.ProjectC.security.jwt.JwtUtil;
import com.Project.ProjectC.security.service.CustomUserDetails;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String dummyPasswordHash;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.dummyPasswordHash = passwordEncoder.encode(java.util.UUID.randomUUID().toString());
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO login(LoginRequestDTO request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElse(null);
        // Run the password check even for unknown emails to avoid a fast user-existence check.
        boolean passwordMatches =
                passwordEncoder.matches(
                        request.getPassword(),
                        user == null ? dummyPasswordHash : user.getPassword());
        if (user == null
                || !passwordMatches
                || user.getDeletedAt() != null
                || !"active".equals(user.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        String authority = "ROLE_" + user.getRole().getName().toUpperCase(Locale.ROOT);
        return new LoginResponseDTO(
                user, jwtUtil.generateToken(user.getEmail(), authority, user.getId()));
    }

    @Transactional(readOnly = true)
    public UserResponseDTO currentUser(CustomUserDetails principal) {
        User user =
                users.findByEmailIgnoreCaseAndDeletedAtIsNull(principal.getUsername())
                        .filter(
                                found ->
                                        found.getId().equals(principal.getUserId())
                                                && "active".equals(found.getStatus()))
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED, "Account unavailable."));
        return new UserResponseDTO(user);
    }
}
