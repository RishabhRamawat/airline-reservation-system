package com.airline.reservation.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for setting an identity password after email OTP verification.
 */
public record SetPasswordRequestDto(

        @NotBlank(message = "Email must not be blank")
        @Email(message = "Email must be a valid email address")
        String email,

        @NotBlank(message = "Password must not be blank")
        String password,

        @NotBlank(message = "Confirm password must not be blank")
        String confirmPassword
) {}
