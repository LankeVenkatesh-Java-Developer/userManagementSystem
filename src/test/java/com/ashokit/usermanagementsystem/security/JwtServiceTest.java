package com.ashokit.usermanagementsystem.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-for-unit-tests-only-0123456789abcdef";

    @Test
    void generateAndParseToken_success() throws InterruptedException {
        JwtService jwtService = new JwtService(SECRET, 900000);

        String token = jwtService.generateToken(42L, "venkatesh@example.com");
        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("venkatesh@example.com", jwtService.extractEmail(token));
        assertEquals(42L, jwtService.extractUserId(token));
    }

    @Test
    void invalidToken_rejected() {
        JwtService jwtService = new JwtService(SECRET, 900000);
        assertFalse(jwtService.isTokenValid("not.a.jwt"));
        assertFalse(jwtService.isTokenValid(""));
    }

    @Test
    void tokenSignedWithDifferentSecret_rejected() {
        JwtService signer = new JwtService(SECRET, 900000);
        JwtService verifier = new JwtService("another-secret-key-for-tests-0123456789abcdef", 900000);

        String token = signer.generateToken(1L, "a@b.com");
        assertFalse(verifier.isTokenValid(token));
    }

    @Test
    void expiredToken_rejected() {
        JwtService jwtService = new JwtService(SECRET, 1); // 1 ms expiry
        String token = jwtService.generateToken(1L, "a@b.com");

        assertThrows(ExpiredJwtException.class, () -> jwtService.parseToken(token));
        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void blankSecret_failsFast() {
        assertThrows(IllegalStateException.class, () -> new JwtService("", 900000));
        assertThrows(IllegalStateException.class, () -> new JwtService("short", 900000));
    }

    @Test
    void claimsExtraction() {
        JwtService jwtService = new JwtService(SECRET, TimeUnit.MINUTES.toMillis(15));
        String token = jwtService.generateToken(7L, "counsellor@example.com");
        Claims claims = jwtService.parseToken(token);
        assertEquals("counsellor@example.com", claims.getSubject());
        assertEquals(7L, ((Number) claims.get("uid")).longValue());
    }
}
