package com.Project.ProjectC.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

@Component
public class JwtUtil {
    private final SecretKey signingKey;
    private final long expiration;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration:3600000}") long expiration) {
        if (secret == null
                || secret.isBlank()
                || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("JWT_SECRET must contain at least 32 UTF-8 bytes");
        }
        if (expiration <= 0) {
            throw new IllegalArgumentException("JWT expiration must be positive milliseconds");
        }
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String generateToken(String email, String role, Long userId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer("projectcar")
                .subject(email)
                .claim("role", role)
                .claim("userId", userId)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expiration)))
                .signWith(signingKey)
                .compact();
    }

    public Claims extractClaims(String token) {
        Claims claims =
                Jwts.parser()
                        .verifyWith(signingKey)
                        .requireIssuer("projectcar")
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();
        if (claims.getSubject() == null
                || claims.getSubject().isBlank()
                || claims.getExpiration() == null
                || claims.getIssuedAt() == null
                || claims.get("userId", Long.class) == null
                || claims.get("role", String.class) == null) {
            throw new JwtException("Required JWT claims are missing");
        }
        return claims;
    }
}
