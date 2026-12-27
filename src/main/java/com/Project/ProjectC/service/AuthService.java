package com.Project.ProjectC.service;

import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.model.LoginRequestDTO;
import com.Project.ProjectC.model.LoginResponseDTO;
import com.Project.ProjectC.model.UserResponseDTO;
import com.Project.ProjectC.repository.RoleRepository;
import com.Project.ProjectC.repository.UserRepository;
import com.Project.ProjectC.security.jwt.JwtUtil;
import com.Project.ProjectC.security.service.CustomUserDetails;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String dummyPasswordHash;
    private final JwtUtil jwtUtil;
    private final RoleRepository roles;
    private final JwtDecoder googleDecoder =
            NimbusJwtDecoder.withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs").build();

    @Value("${google.client-id:}")
    private String googleClientId;

    public AuthService(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            RoleRepository roles) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.roles = roles;
        this.dummyPasswordHash = passwordEncoder.encode(java.util.UUID.randomUUID().toString());
    }

    @Transactional
    public LoginResponseDTO google(String credential) {
        if (googleClientId.isBlank())
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Google sign-in is not configured.");
        Jwt token;
        try {
            token = googleDecoder.decode(credential);
        } catch (JwtException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google sign-in.");
        }
        String issuer = token.getIssuer() == null ? "" : token.getIssuer().toString();
        if (!("https://accounts.google.com".equals(issuer) || "accounts.google.com".equals(issuer))
                || !token.getAudience().contains(googleClientId)
                || !Boolean.TRUE.equals(token.getClaim("email_verified")))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google sign-in.");
        String subject = token.getSubject();
        String email = token.getClaimAsString("email");
        if (subject == null || subject.isBlank() || email == null || email.isBlank())
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Google account has no verified email.");
        User user = users.findByGoogleSubjectAndDeletedAtIsNull(subject).orElse(null);
        if (user == null) {
            User existing = users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElse(null);
            if (existing != null) {
                if (!"customer".equals(existing.getRole().getName())
                        || !"active".equals(existing.getStatus()))
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "This email belongs to another account.");
                existing.setGoogleSubject(subject);
                user = users.saveAndFlush(existing);
            } else {
                user = new User();
                user.setRole(
                        roles.findByName("customer")
                                .orElseThrow(
                                        () ->
                                                new ResponseStatusException(
                                                        HttpStatus.SERVICE_UNAVAILABLE,
                                                        "Customer role is unavailable.")));
                user.setGoogleSubject(subject);
                user.setEmail(email.toLowerCase(Locale.ROOT));
                String givenName = token.getClaimAsString("given_name");
                user.setFirstName(
                        givenName == null || givenName.isBlank() ? "Customer" : givenName);
                user.setLastName(token.getClaimAsString("family_name"));
                user.setPassword(passwordEncoder.encode(java.util.UUID.randomUUID().toString()));
                user = users.saveAndFlush(user);
            }
        }
        if (!"customer".equals(user.getRole().getName()) || !"active".equals(user.getStatus()))
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Customer account is unavailable.");
        return new LoginResponseDTO(
                user, jwtUtil.generateToken(user.getEmail(), "ROLE_CUSTOMER", user.getId()));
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
