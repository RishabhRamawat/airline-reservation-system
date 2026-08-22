package com.airline.reservation.controller;

import com.airline.reservation.dto.auth.AuthResponseDto;
import com.airline.reservation.dto.auth.LoginRequestDto;
import com.airline.reservation.dto.auth.MessageResponseDto;
import com.airline.reservation.dto.auth.RegisterRequestDto;
import com.airline.reservation.dto.auth.ResendOtpRequestDto;
import com.airline.reservation.dto.auth.SetPasswordRequestDto;
import com.airline.reservation.dto.auth.VerifyOtpRequestDto;
import com.airline.reservation.enums.Role;
import com.airline.reservation.service.AuthenticationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private AuthenticationController authenticationController;

    @Test
    @DisplayName("POST /auth/register - Should delegate and return MessageResponseDto")
    void registerShouldDelegate() {
        RegisterRequestDto request = new RegisterRequestDto("passenger@airline.com");
        MessageResponseDto expected = new MessageResponseDto("Registration successful. Please verify your email.");

        when(authenticationService.register(request)).thenReturn(expected);

        MessageResponseDto actual = authenticationController.register(request);

        assertNotNull(actual);
        assertEquals(expected.message(), actual.message());
        verify(authenticationService).register(request);
    }

    @Test
    @DisplayName("POST /auth/verify-otp - Should delegate and return MessageResponseDto")
    void verifyOtpShouldDelegate() {
        VerifyOtpRequestDto request = new VerifyOtpRequestDto("passenger@airline.com", "123456");
        MessageResponseDto expected = new MessageResponseDto("Email verified successfully.");

        when(authenticationService.verifyOtp(request)).thenReturn(expected);

        MessageResponseDto actual = authenticationController.verifyOtp(request);

        assertNotNull(actual);
        assertEquals(expected.message(), actual.message());
        verify(authenticationService).verifyOtp(request);
    }

    @Test
    @DisplayName("POST /auth/resend-otp - Should delegate and return MessageResponseDto")
    void resendOtpShouldDelegate() {
        ResendOtpRequestDto request = new ResendOtpRequestDto("passenger@airline.com");
        MessageResponseDto expected = new MessageResponseDto("A new OTP has been sent.");

        when(authenticationService.resendOtp(request)).thenReturn(expected);

        MessageResponseDto actual = authenticationController.resendOtp(request);

        assertNotNull(actual);
        assertEquals(expected.message(), actual.message());
        verify(authenticationService).resendOtp(request);
    }

    @Test
    @DisplayName("POST /auth/set-password - Should delegate and return MessageResponseDto")
    void setPasswordShouldDelegate() {
        SetPasswordRequestDto request = new SetPasswordRequestDto("passenger@airline.com", "SecurePass123!", "SecurePass123!");
        MessageResponseDto expected = new MessageResponseDto("Password set successfully.");

        when(authenticationService.setPassword(request)).thenReturn(expected);

        MessageResponseDto actual = authenticationController.setPassword(request);

        assertNotNull(actual);
        assertEquals(expected.message(), actual.message());
        verify(authenticationService).setPassword(request);
    }

    @Test
    @DisplayName("POST /auth/login - Should delegate and return AuthResponseDto")
    void loginShouldDelegate() {
        LoginRequestDto request = new LoginRequestDto("passenger@airline.com", "SecurePass123!");
        AuthResponseDto expected = new AuthResponseDto("mock.jwt.token", "Bearer", "user-uuid", "passenger@airline.com", Role.USER);

        when(authenticationService.login(request)).thenReturn(expected);

        AuthResponseDto actual = authenticationController.login(request);

        assertNotNull(actual);
        assertEquals("mock.jwt.token", actual.token());
        assertEquals("Bearer", actual.tokenType());
        assertEquals("user-uuid", actual.userId());
        assertEquals("passenger@airline.com", actual.email());
        assertEquals(Role.USER, actual.role());
        verify(authenticationService).login(request);
    }
}
