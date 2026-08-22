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

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class AuthServiceClientImplTest {

    private RestClient restClient;
    private MockRestServiceServer mockServer;
    private AuthServiceClientImpl authServiceClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://authentication-dxum.onrender.com");
        mockServer = MockRestServiceServer.bindTo(builder).build();
        restClient = builder.build();
        authServiceClient = new AuthServiceClientImpl(restClient);
    }

    @Test
    @DisplayName("Should successfully delegate registration request to Authentication Microservice")
    void shouldDelegateRegistrationSuccessfully() {
        mockServer.expect(requestTo("https://authentication-dxum.onrender.com/auth/register"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.email").value("passenger@airline.com"))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"Registration successful. Please verify your email.\"}"));

        MessageResponseDto response = authServiceClient.register(new RegisterRequestDto("passenger@airline.com"));

        assertNotNull(response);
        assertEquals("Registration successful. Please verify your email.", response.message());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should translate 409 Conflict from Auth Service into AuthServiceException")
    void shouldTranslateConflictException() {
        mockServer.expect(requestTo("https://authentication-dxum.onrender.com/auth/register"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.CONFLICT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"An identity with this email already exists.\"}"));

        AuthServiceException ex = assertThrows(AuthServiceException.class, () ->
                authServiceClient.register(new RegisterRequestDto("existing@airline.com")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals("An identity with this email already exists.", ex.getMessage());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should successfully delegate OTP verification")
    void shouldDelegateVerifyOtpSuccessfully() {
        mockServer.expect(requestTo("https://authentication-dxum.onrender.com/auth/verify-otp"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.email").value("passenger@airline.com"))
                .andExpect(jsonPath("$.otp").value("123456"))
                .andRespond(withSuccess("{\"message\":\"Email verified successfully.\"}", MediaType.APPLICATION_JSON));

        MessageResponseDto response = authServiceClient.verifyOtp(new VerifyOtpRequestDto("passenger@airline.com", "123456"));

        assertNotNull(response);
        assertEquals("Email verified successfully.", response.message());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should translate 400 Bad Request on invalid OTP")
    void shouldTranslateInvalidOtpError() {
        mockServer.expect(requestTo("https://authentication-dxum.onrender.com/auth/verify-otp"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"Invalid or expired OTP.\"}"));

        AuthServiceException ex = assertThrows(AuthServiceException.class, () ->
                authServiceClient.verifyOtp(new VerifyOtpRequestDto("passenger@airline.com", "999999")));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("Invalid or expired OTP.", ex.getMessage());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should successfully delegate resend OTP request")
    void shouldDelegateResendOtpSuccessfully() {
        mockServer.expect(requestTo("https://authentication-dxum.onrender.com/auth/resend-otp"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.email").value("passenger@airline.com"))
                .andRespond(withSuccess("{\"message\":\"A new OTP has been sent.\"}", MediaType.APPLICATION_JSON));

        MessageResponseDto response = authServiceClient.resendOtp(new ResendOtpRequestDto("passenger@airline.com"));

        assertNotNull(response);
        assertEquals("A new OTP has been sent.", response.message());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should successfully delegate set-password request")
    void shouldDelegateSetPasswordSuccessfully() {
        mockServer.expect(requestTo("https://authentication-dxum.onrender.com/auth/set-password"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.email").value("passenger@airline.com"))
                .andExpect(jsonPath("$.password").value("SecurePass123!"))
                .andRespond(withSuccess("{\"message\":\"Password set successfully.\"}", MediaType.APPLICATION_JSON));

        MessageResponseDto response = authServiceClient.setPassword(
                new SetPasswordRequestDto("passenger@airline.com", "SecurePass123!", "SecurePass123!"));

        assertNotNull(response);
        assertEquals("Password set successfully.", response.message());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should successfully delegate login and return AuthResponseDto")
    void shouldDelegateLoginSuccessfully() {
        String jsonResponse = """
                {
                    "token": "mock.jwt.token",
                    "tokenType": "Bearer",
                    "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
                    "email": "passenger@airline.com",
                    "role": "USER"
                }
                """;

        mockServer.expect(requestTo("https://authentication-dxum.onrender.com/auth/login"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.email").value("passenger@airline.com"))
                .andExpect(jsonPath("$.password").value("SecurePass123!"))
                .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

        AuthResponseDto response = authServiceClient.login(new LoginRequestDto("passenger@airline.com", "SecurePass123!"));

        assertNotNull(response);
        assertEquals("mock.jwt.token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals("a1b2c3d4-e5f6-7890-abcd-ef1234567890", response.userId());
        assertEquals("passenger@airline.com", response.email());
        assertEquals(Role.USER, response.role());
        mockServer.verify();
    }

    @Test
    @DisplayName("Should translate 401 Bad Credentials on login failure")
    void shouldTranslateLoginFailure() {
        mockServer.expect(requestTo("https://authentication-dxum.onrender.com/auth/login"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"Invalid email or password.\"}"));

        AuthServiceException ex = assertThrows(AuthServiceException.class, () ->
                authServiceClient.login(new LoginRequestDto("passenger@airline.com", "WrongPassword!")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        assertEquals("Invalid email or password.", ex.getMessage());
        mockServer.verify();
    }
}
