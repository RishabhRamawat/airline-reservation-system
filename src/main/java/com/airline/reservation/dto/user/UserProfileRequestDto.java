package com.airline.reservation.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating or updating an Airline user profile.
 * Contains only Airline-owned domain profile fields.
 */
public record UserProfileRequestDto(

        @NotBlank(message = "First name must not be blank")
        @Size(max = 50, message = "First name must not exceed 50 characters")
        String firstName,

        @NotBlank(message = "Last name must not be blank")
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        String lastName,

        @NotBlank(message = "Phone number must not be blank")
        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber
) {}
