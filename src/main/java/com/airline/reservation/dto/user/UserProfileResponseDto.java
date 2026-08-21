package com.airline.reservation.dto.user;

import com.airline.reservation.enums.Role;

import java.time.LocalDateTime;

/**
 * Response DTO representing an Airline user profile.
 */
public record UserProfileResponseDto(
        Long id,
        String authUserId,
        String email,
        String firstName,
        String lastName,
        String phoneNumber,
        Role role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
