package com.nearbyaccommodation.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nearbyaccommodation.dto.AuthenticatedUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(new ObjectMapper(), "test-secret-key-that-is-long-enough-for-hmac", 3600L);
    }

    @Test
    void createAndVerifyToken_ReturnsUser() {
        AuthenticatedUser original = new AuthenticatedUser(1L, "John", "Doe", "john@example.com", "enduser");
        String token = jwtService.createToken(original);
        Optional<AuthenticatedUser> result = jwtService.verify(token);
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().userId());
        assertEquals("John", result.get().firstName());
        assertEquals("Doe", result.get().lastName());
        assertEquals("john@example.com", result.get().email());
        assertEquals("enduser", result.get().userType());
    }

    @Test
    void verify_WithInvalidToken_ReturnsEmpty() {
        Optional<AuthenticatedUser> result = jwtService.verify("invalid.token.here");
        assertTrue(result.isEmpty());
    }

    @Test
    void verify_WithTamperedToken_ReturnsEmpty() {
        AuthenticatedUser original = new AuthenticatedUser(1L, "John", "Doe", "john@example.com", "enduser");
        String token = jwtService.createToken(original);
        String tampered = token.substring(0, token.lastIndexOf('.') + 1) + "tampered";
        Optional<AuthenticatedUser> result = jwtService.verify(tampered);
        assertTrue(result.isEmpty());
    }

    @Test
    void verify_WithExpiredToken_ReturnsEmpty() {
        JwtService shortLived = new JwtService(new ObjectMapper(), "test-secret-key-that-is-long-enough-for-hmac", 0L);
        AuthenticatedUser user = new AuthenticatedUser(1L, "John", "Doe", "john@example.com", "enduser");
        String token = shortLived.createToken(user);
        Optional<AuthenticatedUser> result = shortLived.verify(token);
        assertTrue(result.isEmpty());
    }
}
