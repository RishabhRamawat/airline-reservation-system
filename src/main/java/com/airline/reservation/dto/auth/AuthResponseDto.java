package com.airline.reservation.dto.auth;

import com.airline.reservation.enums.Role;

/**
 * Response DTO returned after successful authentication.
 */
public record AuthResponseDto(

        // JWT access token (without "Bearer " prefix)
        String token,

        // Token type identifier, always "Bearer"
        String tokenType,

        Long userId,
        String firstName,
        String lastName,
        String email,
        boolean emailVerified,
        Role role
) {}
