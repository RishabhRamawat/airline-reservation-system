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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private AuthServiceClient authServiceClient;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    @Test
    @DisplayName("Should delegate register to AuthServiceClient")
    void shouldDelegateRegister() {
        RegisterRequestDto request = new RegisterRequestDto("passenger@airline.com");
        MessageResponseDto expected = new MessageResponseDto("Registration successful. Please verify your email.");

        when(authServiceClient.register(request)).thenReturn(expected);

        MessageResponseDto actual = authenticationService.register(request);

        assertNotNull(actual);
        assertEquals(expected.message(), actual.message());
        verify(authServiceClient).register(request);
    }

    @Test
    @DisplayName("Should delegate verifyOtp to AuthServiceClient")
    void shouldDelegateVerifyOtp() {
        VerifyOtpRequestDto request = new VerifyOtpRequestDto("passenger@airline.com", "123456");
        MessageResponseDto expected = new MessageResponseDto("Email verified successfully.");

        when(authServiceClient.verifyOtp(request)).thenReturn(expected);

        MessageResponseDto actual = authenticationService.verifyOtp(request);

        assertNotNull(actual);
        assertEquals(expected.message(), actual.message());
        verify(authServiceClient).verifyOtp(request);
    }

    @Test
    @DisplayName("Should delegate resendOtp to AuthServiceClient")
    void shouldDelegateResendOtp() {
        ResendOtpRequestDto request = new ResendOtpRequestDto("passenger@airline.com");
        MessageResponseDto expected = new MessageResponseDto("A new OTP has been sent.");

        when(authServiceClient.resendOtp(request)).thenReturn(expected);

        MessageResponseDto actual = authenticationService.resendOtp(request);

        assertNotNull(actual);
        assertEquals(expected.message(), actual.message());
        verify(authServiceClient).resendOtp(request);
    }

    @Test
    @DisplayName("Should delegate setPassword to AuthServiceClient")
    void shouldDelegateSetPassword() {
        SetPasswordRequestDto request = new SetPasswordRequestDto("passenger@airline.com", "Pass123!", "Pass123!");
        MessageResponseDto expected = new MessageResponseDto("Password set successfully.");

        when(authServiceClient.setPassword(request)).thenReturn(expected);

        MessageResponseDto actual = authenticationService.setPassword(request);

        assertNotNull(actual);
        assertEquals(expected.message(), actual.message());
        verify(authServiceClient).setPassword(request);
    }

    @Test
    @DisplayName("Should delegate login to AuthServiceClient")
    void shouldDelegateLogin() {
        LoginRequestDto request = new LoginRequestDto("passenger@airline.com", "Pass123!");
        AuthResponseDto expected = new AuthResponseDto("token", "Bearer", "uuid", "passenger@airline.com", Role.USER);

        when(authServiceClient.login(request)).thenReturn(expected);

        AuthResponseDto actual = authenticationService.login(request);

        assertNotNull(actual);
        assertEquals("token", actual.token());
        assertEquals("uuid", actual.userId());
        verify(authServiceClient).login(request);
    }
}
