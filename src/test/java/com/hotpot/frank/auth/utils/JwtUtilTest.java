package com.hotpot.frank.auth.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;
    private SecretKey signingKey;
    private String secret = "hotpot-auth-secret-key-2024-please-change-in-production-environment";
    private long accessTokenExpiration = 7200;
    private long refreshTokenExpiration = 604800;

    @BeforeEach
    void setUp() {
        signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        jwtUtil = new JwtUtil();
        jwtUtil.setSecret(secret);
        jwtUtil.setAccessTokenExpiration(accessTokenExpiration);
        jwtUtil.setRefreshTokenExpiration(refreshTokenExpiration);
    }

    @Test
    void testGenerateAccessToken() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtUtil.generateAccessToken(userId, username);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testGenerateRefreshToken() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtUtil.generateRefreshToken(userId, username);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testParseToken() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtUtil.generateAccessToken(userId, username);

        Claims claims = jwtUtil.parseToken(token);

        assertNotNull(claims);
        assertEquals(username, claims.getSubject());
        assertEquals(userId, claims.get("userId", Long.class));
    }

    @Test
    void testGetUsernameFromToken() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtUtil.generateAccessToken(userId, username);

        String extractedUsername = jwtUtil.getUsernameFromToken(token);

        assertEquals(username, extractedUsername);
    }

    @Test
    void testGetUserIdFromToken() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtUtil.generateAccessToken(userId, username);

        Long extractedUserId = jwtUtil.getUserIdFromToken(token);

        assertEquals(userId, extractedUserId);
    }

    @Test
    void testIsTokenExpired() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtUtil.generateAccessToken(userId, username);

        boolean isExpired = jwtUtil.isTokenExpired(token);

        assertFalse(isExpired);
    }

    @Test
    void testValidateToken() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtUtil.generateAccessToken(userId, username);

        boolean isValid = jwtUtil.validateToken(token, username);

        assertTrue(isValid);
    }

    @Test
    void testValidateTokenWithWrongUsername() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtUtil.generateAccessToken(userId, username);

        boolean isValid = jwtUtil.validateToken(token, "wronguser");

        assertFalse(isValid);
    }

    @Test
    void testGetExpirationFromToken() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtUtil.generateAccessToken(userId, username);

        Long expiresIn = jwtUtil.getExpirationFromToken(token);

        assertNotNull(expiresIn);
        assertTrue(expiresIn > 0);
        assertTrue(expiresIn <= 7200);
    }

    @Test
    void testGetTokenType() {
        Long userId = 1L;
        String username = "testuser";

        String accessToken = jwtUtil.generateAccessToken(userId, username);
        String refreshToken = jwtUtil.generateRefreshToken(userId, username);

        String accessTokenType = jwtUtil.getTokenType(accessToken);
        String refreshTokenType = jwtUtil.getTokenType(refreshToken);

        assertEquals("access", accessTokenType);
        assertEquals("refresh", refreshTokenType);
    }
}
