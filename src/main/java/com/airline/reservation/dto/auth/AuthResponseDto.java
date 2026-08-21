package com.airline.reservation.dto.auth;

import com.airline.reservation.enums.Role;

/**
 * Response DTO returned after successful authentication.
 */
public record AuthResponseDto(

        // JWT access token (without "Bearer " prefix)
        String token,

        // Token type identifier, typically "Bearer"
        String tokenType,

        // Authentication Service identity UUID
        String userId,

        String email,

        Role role
) {}
