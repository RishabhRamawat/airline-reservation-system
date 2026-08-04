package com.airline.reservation.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for email OTP verification.
 */
public record VerifyOtpRequestDto(

        @NotBlank(message = "Email must not be blank")
        @Email(message = "Email must be a valid email address")
        String email,

        @NotBlank(message = "OTP must not be blank")
        String otp
) {}
