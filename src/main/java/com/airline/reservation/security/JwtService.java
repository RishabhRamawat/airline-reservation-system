package com.airline.reservation.security;

import com.airline.reservation.constant.SecurityConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

/**
 * Stateless service for JWT parsing and cryptographic validation.
 * Uses HMAC-SHA signing with a Base64-decoded shared secret.
 */
@Service
public class JwtService {

    private final SecretKey signingKey;

    public JwtService(@Value(SecurityConstants.JWT_SECRET_KEY) String secret) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Extracts the subject (typically user email) from the token.
     */
    public String extractSubject(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Alias for extracting username/email from the token subject.
     */
    public String extractUsername(String token) {
        return extractSubject(token);
    }

    /**
     * Extracts the auth user ID from the token's userId claim.
     */
    public String extractUserId(String token) {
        return extractClaim(token, claims -> claims.get(SecurityConstants.CLAIM_USER_ID, String.class));
    }

    /**
     * Extracts the role claim from the token.
     */
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get(SecurityConstants.CLAIM_ROLE, String.class));
    }

    /**
     * Extracts the expiration date from the token.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extracts a single claim using the provided resolver function.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Validates the token signature and verifies it is not expired.
     *
     * @param token JWT to validate
     * @return true if the token signature is valid and not expired, false otherwise
     */
    public boolean isTokenValid(String token) {
        try {
            return !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Checks whether the token has expired.
     */
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Parses and cryptographically verifies the token signature, returning all claims.
     * Throws JwtException if the signature is invalid, token is expired, or payload is malformed.
     */
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
