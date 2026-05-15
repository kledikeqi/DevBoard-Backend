package com.imtech.devboard.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtUtilsTest {

    private JwtUtils jwtUtils;
    private final String testEmail = "test@example.com";
    private final String testSecret = "this-is-a-secret-key-for-testing-min-32-chars!";

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", testSecret);
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 3600000L);
    }

    @Test
    void generateToken_shouldCreateValidToken() {
        String token = jwtUtils.generateToken(testEmail);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void extractEmail_shouldReturnCorrectEmail() {
        String token = jwtUtils.generateToken(testEmail);
        String extracted = jwtUtils.extractEmail(token);
        assertEquals(testEmail, extracted);
    }

    @Test
    void validateToken_shouldReturnTrueForValidToken() {
        String token = jwtUtils.generateToken(testEmail);
        assertTrue(jwtUtils.validateToken(token));
    }

    @Test
    void validateToken_shouldReturnFalseForExpiredToken() {
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", -1000L);
        String token = jwtUtils.generateToken(testEmail);
        assertFalse(jwtUtils.validateToken(token));
    }

    @Test
    void validateToken_shouldReturnFalseForInvalidToken() {
        assertFalse(jwtUtils.validateToken("invalid.token.here"));
    }
}