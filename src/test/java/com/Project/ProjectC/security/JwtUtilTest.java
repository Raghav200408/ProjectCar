package com.Project.ProjectC.security;

import static org.junit.jupiter.api.Assertions.*;

import com.Project.ProjectC.security.jwt.JwtUtil;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;

class JwtUtilTest {
    private static final String SECRET = "test-only-secret-for-projectcar-0123456789";
    private final JwtUtil jwtUtil = new JwtUtil(SECRET, 3600000);

    @Test
    void rejectsWeakKeyAndInvalidLifetime() {
        assertThrows(IllegalArgumentException.class, () -> new JwtUtil("short", 3600000));
        assertThrows(IllegalArgumentException.class, () -> new JwtUtil(SECRET, 0));
    }

    @Test
    void roundTripPreservesClaimsAndExpiry() {
        var claims =
                jwtUtil.extractClaims(jwtUtil.generateToken("a@example.com", "ROLE_MANAGER", 1L));
        assertEquals("a@example.com", claims.getSubject());
        assertEquals("ROLE_MANAGER", claims.get("role"));
        assertEquals(1L, claims.get("userId", Long.class));
        assertEquals(3600000, claims.getExpiration().getTime() - claims.getIssuedAt().getTime());
    }

    @Test
    void rejectsSignedTokensWithoutExpiryOrUserIdentity() {
        String noExpiry =
                Jwts.builder()
                        .issuer("projectcar")
                        .subject("a@example.com")
                        .claim("role", "ROLE_MANAGER")
                        .claim("userId", 1L)
                        .issuedAt(new Date())
                        .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                        .compact();
        assertThrows(JwtException.class, () -> jwtUtil.extractClaims(noExpiry));
    }

    @Test
    void rejectsTokenSignedWithAnotherKey() {
        String token =
                new JwtUtil("another-test-secret-for-projectcar-0123456789", 3600000)
                        .generateToken("a@example.com", "ROLE_MANAGER", 1L);
        assertThrows(JwtException.class, () -> jwtUtil.extractClaims(token));
    }
}
