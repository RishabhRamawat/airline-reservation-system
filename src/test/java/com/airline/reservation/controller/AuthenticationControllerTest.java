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

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private AuthenticationController controller;

    @Test
    @DisplayName("Should delegate register to AuthenticationService")
    void shouldDelegateRegister() {
        RegisterRequestDto request = new RegisterRequestDto("user@airline.com");
        MessageResponseDto expected = new MessageResponseDto("OTP sent");
        when(authenticationService.register(request)).thenReturn(expected);

        MessageResponseDto response = controller.register(request);

        assertEquals(expected, response);
        verify(authenticationService).register(request);
    }

    @Test
    @DisplayName("Should delegate verifyOtp to AuthenticationService")
    void shouldDelegateVerifyOtp() {
        VerifyOtpRequestDto request = new VerifyOtpRequestDto("user@airline.com", "123456");
        MessageResponseDto expected = new MessageResponseDto("Verified");
        when(authenticationService.verifyOtp(request)).thenReturn(expected);

        MessageResponseDto response = controller.verifyOtp(request);

        assertEquals(expected, response);
        verify(authenticationService).verifyOtp(request);
    }

    @Test
    @DisplayName("Should delegate resendOtp to AuthenticationService")
    void shouldDelegateResendOtp() {
        ResendOtpRequestDto request = new ResendOtpRequestDto("user@airline.com");
        MessageResponseDto expected = new MessageResponseDto("Resent");
        when(authenticationService.resendOtp(request)).thenReturn(expected);

        MessageResponseDto response = controller.resendOtp(request);

        assertEquals(expected, response);
        verify(authenticationService).resendOtp(request);
    }

    @Test
    @DisplayName("Should delegate setPassword to AuthenticationService")
    void shouldDelegateSetPassword() {
        SetPasswordRequestDto request = new SetPasswordRequestDto("user@airline.com", "pass", "pass");
        MessageResponseDto expected = new MessageResponseDto("Password set");
        when(authenticationService.setPassword(request)).thenReturn(expected);

        MessageResponseDto response = controller.setPassword(request);

        assertEquals(expected, response);
        verify(authenticationService).setPassword(request);
    }

    @Test
    @DisplayName("Should delegate login to AuthenticationService")
    void shouldDelegateLogin() {
        LoginRequestDto request = new LoginRequestDto("user@airline.com", "pass");
        AuthResponseDto expected = new AuthResponseDto("token", "Bearer", UUID.randomUUID().toString(), "user@airline.com", Role.USER);
        when(authenticationService.login(request)).thenReturn(expected);

        AuthResponseDto response = controller.login(request);

        assertEquals(expected, response);
        verify(authenticationService).login(request);
    }
}
