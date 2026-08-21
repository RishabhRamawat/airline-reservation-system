package com.airline.reservation.dto.user;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for creating or updating an Airline user profile.
 * Contains only Airline-owned domain profile fields.
 */
public record UserProfileRequestDto(

        @NotBlank(message = "First name must not be blank")
        String firstName,

        @NotBlank(message = "Last name must not be blank")
        String lastName,

        @NotBlank(message = "Phone number must not be blank")
        String phoneNumber
) {}
