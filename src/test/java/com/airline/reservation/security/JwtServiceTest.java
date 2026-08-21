package com.airline.reservation.security;

import com.airline.reservation.constant.SecurityConstants;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    // 256-bit test secret (32 bytes) encoded in Base64
    private static final String RAW_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private static final String BASE64_SECRET = Encoders.BASE64.encode(RAW_SECRET.getBytes());

    private JwtService jwtService;
    private SecretKey testSigningKey;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(BASE64_SECRET);
        testSigningKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(BASE64_SECRET));
    }

    private String createTestToken(String subject, String userId, String role, long validityMs) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(subject)
                .claim(SecurityConstants.CLAIM_USER_ID, userId)
                .claim(SecurityConstants.CLAIM_ROLE, role)
                .issuedAt(new Date(now))
                .expiration(new Date(now + validityMs))
                .signWith(testSigningKey)
                .compact();
    }

    @Test
    @DisplayName("Should extract claims correctly from a valid JWT")
    void shouldExtractClaimsFromValidToken() {
        String expectedEmail = "pilot@airline.com";
        String expectedUserId = UUID.randomUUID().toString();
        String expectedRole = "ADMIN";

        String token = createTestToken(expectedEmail, expectedUserId, expectedRole, 60_000);

        assertTrue(jwtService.isTokenValid(token));
        assertEquals(expectedEmail, jwtService.extractSubject(token));
        assertEquals(expectedEmail, jwtService.extractUsername(token));
        assertEquals(expectedUserId, jwtService.extractUserId(token));
        assertEquals(expectedRole, jwtService.extractRole(token));
        assertNotNull(jwtService.extractExpiration(token));
        assertFalse(jwtService.isTokenExpired(token));
    }

    @Test
    @DisplayName("Should reject an expired JWT token")
    void shouldRejectExpiredToken() {
        String token = createTestToken("user@airline.com", UUID.randomUUID().toString(), "USER", -10_000);

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    @DisplayName("Should reject a JWT signed with a different key (invalid signature)")
    void shouldRejectTokenWithInvalidSignature() {
        SecretKey differentKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(
                Encoders.BASE64.encode("DifferentSecretKeyForSigningVerification1234567890".getBytes())
        ));

        String token = Jwts.builder()
                .subject("tampered@airline.com")
                .claim(SecurityConstants.CLAIM_USER_ID, UUID.randomUUID().toString())
                .claim(SecurityConstants.CLAIM_ROLE, "USER")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(differentKey)
                .compact();

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    @DisplayName("Should reject malformed token strings")
    void shouldRejectMalformedToken() {
        assertFalse(jwtService.isTokenValid("not.a.valid.jwt.token"));
        assertFalse(jwtService.isTokenValid(""));
    }
}
