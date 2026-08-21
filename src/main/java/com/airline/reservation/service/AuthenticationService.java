package com.airline.reservation.service;

import com.airline.reservation.dto.auth.AuthResponseDto;
import com.airline.reservation.dto.auth.LoginRequestDto;
import com.airline.reservation.dto.auth.MessageResponseDto;
import com.airline.reservation.dto.auth.RegisterRequestDto;
import com.airline.reservation.dto.auth.ResendOtpRequestDto;
import com.airline.reservation.dto.auth.SetPasswordRequestDto;
import com.airline.reservation.dto.auth.VerifyOtpRequestDto;

/**
 * Service contract for user authentication operations.
 * Delegates credential management to the Authentication Microservice and handles profile synchronization.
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
     * Sets an identity password after email OTP verification.
     *
     * @param request set password details
     * @return confirmation message
     */
    MessageResponseDto setPassword(SetPasswordRequestDto request);

    /**
     * Authenticates user credentials, generates a JWT token, and synchronizes the local User profile.
     *
     * @param request login credentials
     * @return authentication response containing JWT and identity details
     */
    AuthResponseDto login(LoginRequestDto request);
}
