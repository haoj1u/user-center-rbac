package com.ucrbac.security;

import com.ucrbac.config.JwtProperties;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenProviderTest {

    private static final String SECRET = Base64.getEncoder().encodeToString(
            "unit-test-secret-key-for-jwt-token-provider-0123456789".getBytes(StandardCharsets.UTF_8));

    private static final String OTHER_SECRET = Base64.getEncoder().encodeToString(
            "another-secret-key-for-jwt-token-provider-9876543210abc".getBytes(StandardCharsets.UTF_8));

    private JwtTokenProvider provider(Duration accessTtl, String secret) {
        return new JwtTokenProvider(new JwtProperties(secret, "ucrbac-test", accessTtl, Duration.ofDays(7)));
    }

    @Test
    void createAndParseAccessToken() {
        JwtTokenProvider provider = provider(Duration.ofMinutes(15), SECRET);
        String token = provider.createAccessToken(1L, "admin", 3, "sid-1");

        JwtTokenProvider.AccessTokenClaims claims = provider.parseAccessToken(token);

        assertEquals(1L, claims.userId());
        assertEquals("admin", claims.username());
        assertEquals(3, claims.permVersion());
        assertEquals("sid-1", claims.sid());
        assertNotNull(claims.jti());
        assertTrue(claims.expiresAt().isAfter(Instant.now()));
    }

    @Test
    void rejectExpiredToken() {
        String token = provider(Duration.ofSeconds(-1), SECRET).createAccessToken(1L, "admin", 0, "sid");

        assertThrows(ExpiredJwtException.class,
                () -> provider(Duration.ofMinutes(15), SECRET).parseAccessToken(token));
    }

    @Test
    void rejectTokenSignedWithAnotherSecret() {
        String token = provider(Duration.ofMinutes(15), SECRET).createAccessToken(1L, "admin", 0, "sid");

        assertThrows(JwtException.class,
                () -> provider(Duration.ofMinutes(15), OTHER_SECRET).parseAccessToken(token));
    }
}
