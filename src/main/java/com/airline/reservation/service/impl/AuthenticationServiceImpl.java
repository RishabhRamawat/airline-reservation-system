package com.airline.reservation.service.impl;

import com.airline.reservation.client.AuthServiceClient;
import com.airline.reservation.dto.auth.AuthResponseDto;
import com.airline.reservation.dto.auth.LoginRequestDto;
import com.airline.reservation.dto.auth.MessageResponseDto;
import com.airline.reservation.dto.auth.RegisterRequestDto;
import com.airline.reservation.dto.auth.ResendOtpRequestDto;
import com.airline.reservation.dto.auth.SetPasswordRequestDto;
import com.airline.reservation.dto.auth.VerifyOtpRequestDto;
import com.airline.reservation.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Implementation of AuthenticationService delegating credential, OTP, and login operations
 * strictly to the external Authentication Microservice via AuthServiceClient.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthServiceClient authServiceClient;

    @Override
    public MessageResponseDto register(RegisterRequestDto request) {
        log.info("Processing registration request");
        return authServiceClient.register(request);
    }

    @Override
    public MessageResponseDto verifyOtp(VerifyOtpRequestDto request) {
        log.info("Processing OTP verification request");
        return authServiceClient.verifyOtp(request);
    }

    @Override
    public MessageResponseDto resendOtp(ResendOtpRequestDto request) {
        log.info("Processing resend OTP request");
        return authServiceClient.resendOtp(request);
    }

    @Override
    public MessageResponseDto setPassword(SetPasswordRequestDto request) {
        log.info("Processing set-password request");
        return authServiceClient.setPassword(request);
    }

    @Override
    public AuthResponseDto login(LoginRequestDto request) {
        log.info("Processing login request");
        return authServiceClient.login(request);
    }
}
