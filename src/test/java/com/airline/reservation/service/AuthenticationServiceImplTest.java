package com.airline.reservation.service;

import com.airline.reservation.client.AuthServiceClient;
import com.airline.reservation.dto.auth.AuthResponseDto;
import com.airline.reservation.dto.auth.LoginRequestDto;
import com.airline.reservation.dto.auth.MessageResponseDto;
import com.airline.reservation.dto.auth.RegisterRequestDto;
import com.airline.reservation.dto.auth.ResendOtpRequestDto;
import com.airline.reservation.dto.auth.SetPasswordRequestDto;
import com.airline.reservation.dto.auth.VerifyOtpRequestDto;
import com.airline.reservation.enums.Role;
import com.airline.reservation.service.impl.AuthenticationServiceImpl;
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
class AuthenticationServiceImplTest {

    @Mock
    private AuthServiceClient authServiceClient;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    @Test
    @DisplayName("Should delegate register call to AuthServiceClient")
    void shouldDelegateRegister() {
        RegisterRequestDto request = new RegisterRequestDto("new@airline.com");
        MessageResponseDto expected = new MessageResponseDto("OTP sent");
        when(authServiceClient.register(request)).thenReturn(expected);

        MessageResponseDto result = authenticationService.register(request);

        assertEquals(expected, result);
        verify(authServiceClient).register(request);
    }

    @Test
    @DisplayName("Should delegate verifyOtp call to AuthServiceClient")
    void shouldDelegateVerifyOtp() {
        VerifyOtpRequestDto request = new VerifyOtpRequestDto("test@airline.com", "123456");
        MessageResponseDto expected = new MessageResponseDto("Verified");
        when(authServiceClient.verifyOtp(request)).thenReturn(expected);

        MessageResponseDto result = authenticationService.verifyOtp(request);

        assertEquals(expected, result);
        verify(authServiceClient).verifyOtp(request);
    }

    @Test
    @DisplayName("Should delegate resendOtp call to AuthServiceClient")
    void shouldDelegateResendOtp() {
        ResendOtpRequestDto request = new ResendOtpRequestDto("test@airline.com");
        MessageResponseDto expected = new MessageResponseDto("Resent");
        when(authServiceClient.resendOtp(request)).thenReturn(expected);

        MessageResponseDto result = authenticationService.resendOtp(request);

        assertEquals(expected, result);
        verify(authServiceClient).resendOtp(request);
    }

    @Test
    @DisplayName("Should delegate setPassword call to AuthServiceClient")
    void shouldDelegateSetPassword() {
        SetPasswordRequestDto request = new SetPasswordRequestDto("test@airline.com", "pass123", "pass123");
        MessageResponseDto expected = new MessageResponseDto("Password set");
        when(authServiceClient.setPassword(request)).thenReturn(expected);

        MessageResponseDto result = authenticationService.setPassword(request);

        assertEquals(expected, result);
        verify(authServiceClient).setPassword(request);
    }

    @Test
    @DisplayName("Should delegate login call directly to AuthServiceClient without modifying database")
    void shouldDelegateLoginDirectly() {
        String authUserId = UUID.randomUUID().toString();
        String email = "pilot@airline.com";
        LoginRequestDto request = new LoginRequestDto(email, "password123");
        AuthResponseDto authResponse = new AuthResponseDto("jwt.token", "Bearer", authUserId, email, Role.USER);

        when(authServiceClient.login(request)).thenReturn(authResponse);

        AuthResponseDto result = authenticationService.login(request);

        assertEquals(authResponse, result);
        verify(authServiceClient).login(request);
    }
}
