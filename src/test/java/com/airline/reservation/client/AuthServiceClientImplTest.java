package com.airline.reservation.client;

import com.airline.reservation.client.impl.AuthServiceClientImpl;
import com.airline.reservation.dto.auth.AuthResponseDto;
import com.airline.reservation.dto.auth.LoginRequestDto;
import com.airline.reservation.dto.auth.MessageResponseDto;
import com.airline.reservation.dto.auth.RegisterRequestDto;
import com.airline.reservation.dto.auth.ResendOtpRequestDto;
import com.airline.reservation.dto.auth.SetPasswordRequestDto;
import com.airline.reservation.dto.auth.VerifyOtpRequestDto;
import com.airline.reservation.enums.Role;
import com.airline.reservation.exception.AuthServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class AuthServiceClientImplTest {

    private static final String BASE_URL = "http://localhost:8083";

    private MockRestServiceServer mockServer;
    private AuthServiceClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        mockServer = MockRestServiceServer.bindTo(builder).build();
        client = new AuthServiceClientImpl(builder.build());
    }

    @Test
    @DisplayName("Should successfully delegate registration request")
    void shouldDelegateRegistration() {
        mockServer.expect(requestTo(BASE_URL + "/auth/register"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"OTP sent to your email successfully\"}"));

        MessageResponseDto response = client.register(new RegisterRequestDto("user@airline.com"));

        assertNotNull(response);
        assertEquals("OTP sent to your email successfully", response.message());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should successfully delegate OTP verification request")
    void shouldDelegateVerifyOtp() {
        mockServer.expect(requestTo(BASE_URL + "/auth/verify-otp"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"Email verified successfully\"}"));

        MessageResponseDto response = client.verifyOtp(new VerifyOtpRequestDto("user@airline.com", "123456"));

        assertNotNull(response);
        assertEquals("Email verified successfully", response.message());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should successfully delegate resend OTP request")
    void shouldDelegateResendOtp() {
        mockServer.expect(requestTo(BASE_URL + "/auth/resend-otp"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"OTP resent successfully\"}"));

        MessageResponseDto response = client.resendOtp(new ResendOtpRequestDto("user@airline.com"));

        assertNotNull(response);
        assertEquals("OTP resent successfully", response.message());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should successfully delegate set password request")
    void shouldDelegateSetPassword() {
        mockServer.expect(requestTo(BASE_URL + "/auth/set-password"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"Password set successfully\"}"));

        MessageResponseDto response = client.setPassword(
                new SetPasswordRequestDto("user@airline.com", "SecurePass123!", "SecurePass123!")
        );

        assertNotNull(response);
        assertEquals("Password set successfully", response.message());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should successfully delegate login request")
    void shouldDelegateLogin() {
        String authUserId = UUID.randomUUID().toString();
        mockServer.expect(requestTo(BASE_URL + "/auth/login"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(String.format("{\"token\":\"mock.jwt.token\",\"tokenType\":\"Bearer\",\"userId\":\"%s\",\"email\":\"user@airline.com\",\"role\":\"USER\"}", authUserId)));

        AuthResponseDto response = client.login(new LoginRequestDto("user@airline.com", "SecurePass123!"));

        assertNotNull(response);
        assertEquals("mock.jwt.token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals(authUserId, response.userId());
        assertEquals("user@airline.com", response.email());
        assertEquals(Role.USER, response.role());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should translate 400 Bad Request error response from Auth Microservice")
    void shouldHandleBadRequestError() {
        mockServer.expect(requestTo(BASE_URL + "/auth/verify-otp"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"Invalid or expired OTP\"}"));

        AuthServiceException exception = assertThrows(AuthServiceException.class, () ->
                client.verifyOtp(new VerifyOtpRequestDto("user@airline.com", "000000"))
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Invalid or expired OTP", exception.getMessage());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should translate 401 Unauthorized error response on invalid credentials")
    void shouldHandleUnauthorizedError() {
        mockServer.expect(requestTo(BASE_URL + "/auth/login"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"Invalid credentials provided\"}"));

        AuthServiceException exception = assertThrows(AuthServiceException.class, () ->
                client.login(new LoginRequestDto("user@airline.com", "WrongPassword"))
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertEquals("Invalid credentials provided", exception.getMessage());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should translate 409 Conflict error on duplicate registration")
    void shouldHandleConflictError() {
        mockServer.expect(requestTo(BASE_URL + "/auth/register"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"Identity already registered with this email\"}"));

        AuthServiceException exception = assertThrows(AuthServiceException.class, () ->
                client.register(new RegisterRequestDto("existing@airline.com"))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Identity already registered with this email", exception.getMessage());
        mockServer.verify();
    }
}
