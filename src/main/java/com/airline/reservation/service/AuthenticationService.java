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
 * Delegates credential management and authentication lifecycle to the Authentication Microservice.
 */
public interface AuthenticationService {

    MessageResponseDto register(RegisterRequestDto request);

    MessageResponseDto verifyOtp(VerifyOtpRequestDto request);

    MessageResponseDto resendOtp(ResendOtpRequestDto request);

    MessageResponseDto setPassword(SetPasswordRequestDto request);

    AuthResponseDto login(LoginRequestDto request);
}
