package com.airline.reservation.service;

import com.airline.reservation.dto.auth.AuthResponseDto;
import com.airline.reservation.dto.auth.LoginRequestDto;
import com.airline.reservation.dto.auth.MessageResponseDto;
import com.airline.reservation.dto.auth.RegisterRequestDto;
import com.airline.reservation.dto.auth.ResendOtpRequestDto;
import com.airline.reservation.dto.auth.VerifyOtpRequestDto;

/**
 * Service contract for user authentication operations.
 * Handles registration, email verification, and login.
 */
public interface AuthenticationService {

    /**
     * Registers a new user and triggers email OTP verification.
     *
     * @param request registration details
     * @return confirmation message
     */
    MessageResponseDto register(RegisterRequestDto request);

    /**
     * Verifies a user's email address using the provided OTP.
     *
     * @param request email and OTP to verify
     * @return verification result message
     */
    MessageResponseDto verifyOtp(VerifyOtpRequestDto request);

    /**
     * Generates and sends a new verification OTP to the user's email.
     *
     * @param request email to resend OTP to
     * @return confirmation message
     */
    MessageResponseDto resendOtp(ResendOtpRequestDto request);

    /**
     * Authenticates user credentials and generates a JWT token.
     *
     * @param request login credentials
     * @return authentication response containing JWT and user details
     */
    AuthResponseDto login(LoginRequestDto request);
}
