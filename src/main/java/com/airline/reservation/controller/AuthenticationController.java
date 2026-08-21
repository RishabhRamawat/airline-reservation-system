package com.airline.reservation.controller;

import com.airline.reservation.dto.auth.AuthResponseDto;
import com.airline.reservation.dto.auth.LoginRequestDto;
import com.airline.reservation.dto.auth.MessageResponseDto;
import com.airline.reservation.dto.auth.RegisterRequestDto;
import com.airline.reservation.dto.auth.ResendOtpRequestDto;
import com.airline.reservation.dto.auth.SetPasswordRequestDto;
import com.airline.reservation.dto.auth.VerifyOtpRequestDto;
import com.airline.reservation.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing authentication endpoints for the Airline Reservation System.
 * Pure delegation layer to the application service and Authentication Microservice.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponseDto register(@Valid @RequestBody RegisterRequestDto request) {
        return authenticationService.register(request);
    }

    @PostMapping("/verify-otp")
    @ResponseStatus(HttpStatus.OK)
    public MessageResponseDto verifyOtp(@Valid @RequestBody VerifyOtpRequestDto request) {
        return authenticationService.verifyOtp(request);
    }

    @PostMapping("/resend-otp")
    @ResponseStatus(HttpStatus.OK)
    public MessageResponseDto resendOtp(@Valid @RequestBody ResendOtpRequestDto request) {
        return authenticationService.resendOtp(request);
    }

    @PostMapping("/set-password")
    @ResponseStatus(HttpStatus.OK)
    public MessageResponseDto setPassword(@Valid @RequestBody SetPasswordRequestDto request) {
        return authenticationService.setPassword(request);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public AuthResponseDto login(@Valid @RequestBody LoginRequestDto request) {
        return authenticationService.login(request);
    }
}
