package com.airline.reservation.client.impl;

import com.airline.reservation.client.AuthServiceClient;
import com.airline.reservation.dto.auth.AuthResponseDto;
import com.airline.reservation.dto.auth.LoginRequestDto;
import com.airline.reservation.dto.auth.MessageResponseDto;
import com.airline.reservation.dto.auth.RegisterRequestDto;
import com.airline.reservation.dto.auth.ResendOtpRequestDto;
import com.airline.reservation.dto.auth.SetPasswordRequestDto;
import com.airline.reservation.dto.auth.VerifyOtpRequestDto;
import com.airline.reservation.exception.AuthServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.nio.charset.StandardCharsets;

/**
 * Implementation of AuthServiceClient using Spring's RestClient.
 * Encapsulates all remote Authentication Microservice HTTP communication and error translation.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthServiceClientImpl implements AuthServiceClient {

    private final RestClient authRestClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public MessageResponseDto register(RegisterRequestDto request) {
        log.info("Delegating registration request to Authentication Service");
        return post("/auth/register", request, MessageResponseDto.class);
    }

    @Override
    public MessageResponseDto verifyOtp(VerifyOtpRequestDto request) {
        log.info("Delegating OTP verification request to Authentication Service");
        return post("/auth/verify-otp", request, MessageResponseDto.class);
    }

    @Override
    public MessageResponseDto resendOtp(ResendOtpRequestDto request) {
        log.info("Delegating resend OTP request to Authentication Service");
        return post("/auth/resend-otp", request, MessageResponseDto.class);
    }

    @Override
    public MessageResponseDto setPassword(SetPasswordRequestDto request) {
        log.info("Delegating set password request to Authentication Service");
        return post("/auth/set-password", request, MessageResponseDto.class);
    }

    @Override
    public AuthResponseDto login(LoginRequestDto request) {
        log.info("Delegating login request to Authentication Service");
        return post("/auth/login", request, AuthResponseDto.class);
    }

    private <T> T post(String uri, Object body, Class<T> responseType) {
        try {
            return authRestClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, resp) -> {
                        String responseBody = new String(resp.getBody().readAllBytes(), StandardCharsets.UTF_8);
                        String message = extractErrorMessage(responseBody, resp.getStatusCode());
                        throw new AuthServiceException(resp.getStatusCode(), message);
                    })
                    .body(responseType);
        } catch (AuthServiceException e) {
            throw e;
        } catch (RestClientResponseException e) {
            String message = extractErrorMessage(e.getResponseBodyAsString(), e.getStatusCode());
            throw new AuthServiceException(e.getStatusCode(), message, e);
        } catch (Exception e) {
            log.error("Failed to communicate with Authentication Service at {}: {}", uri, e.getMessage());
            throw new AuthServiceException(
                    HttpStatus.BAD_GATEWAY,
                    "Authentication Service is currently unavailable. Please try again later.",
                    e
            );
        }
    }

    private String extractErrorMessage(String rawJson, HttpStatusCode statusCode) {
        if (rawJson != null && !rawJson.isBlank()) {
            try {
                JsonNode node = objectMapper.readTree(rawJson);
                if (node.has("message") && !node.get("message").isNull()) {
                    return node.get("message").asText();
                }
            } catch (Exception ignored) {
            }
            return rawJson.trim();
        }
        return "Authentication operation failed with status " + statusCode;
    }
}
