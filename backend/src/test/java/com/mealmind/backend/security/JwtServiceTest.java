package com.mealmind.backend.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.mealmind.backend.config.JwtProperties;
import com.mealmind.backend.entity.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private static final String SECRET = "test-only-jwt-signing-secret-that-is-at-least-32-bytes-long";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(new JwtProperties(SECRET, 3_600_000L));
    }

    @Test
    void generateTokenCreatesValidTokenWithUserIdAsSubject() {
        var token = jwtService.generateToken(42L);

        assertThat(jwtService.isTokenValid(token)).isTrue();
        assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
        assertThat(jwtService.getExpirationSeconds()).isEqualTo(3_600L);
    }

    @Test
    void roleClaimRoundTripsAndDefaultsToUser() {
        assertThat(jwtService.extractRole(jwtService.generateToken(1L, Role.ADMIN))).isEqualTo(Role.ADMIN);
        assertThat(jwtService.extractRole(jwtService.generateToken(1L))).isEqualTo(Role.USER);
    }

    @Test
    void expiredTokenIsInvalid() {
        var signingKey = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        var expiredToken = Jwts.builder()
                .subject("42")
                .issuedAt(new Date(System.currentTimeMillis() - 2_000))
                .expiration(new Date(System.currentTimeMillis() - 1_000))
                .signWith(signingKey)
                .compact();

        assertThat(jwtService.isTokenValid(expiredToken)).isFalse();
    }
}
