package com.airline.reservation.client;

import com.airline.reservation.dto.auth.AuthResponseDto;
import com.airline.reservation.dto.auth.LoginRequestDto;
import com.airline.reservation.dto.auth.MessageResponseDto;
import com.airline.reservation.dto.auth.RegisterRequestDto;
import com.airline.reservation.dto.auth.ResendOtpRequestDto;
import com.airline.reservation.dto.auth.SetPasswordRequestDto;
import com.airline.reservation.dto.auth.VerifyOtpRequestDto;

/**
 * Client interface for interacting with the external Authentication Microservice REST API.
 */
public interface AuthServiceClient {

    MessageResponseDto register(RegisterRequestDto request);

    MessageResponseDto verifyOtp(VerifyOtpRequestDto request);

    MessageResponseDto resendOtp(ResendOtpRequestDto request);

    MessageResponseDto setPassword(SetPasswordRequestDto request);

    AuthResponseDto login(LoginRequestDto request);
}
