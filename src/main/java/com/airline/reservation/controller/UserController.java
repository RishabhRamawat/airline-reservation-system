package com.airline.reservation.controller;

import com.airline.reservation.dto.user.UserProfileRequestDto;
import com.airline.reservation.dto.user.UserProfileResponseDto;
import com.airline.reservation.security.JwtUserPrincipal;
import com.airline.reservation.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for authenticated Airline user profile management.
 * Obtains authUserId strictly from the verified JWT principal.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/profile")
    public ResponseEntity<UserProfileResponseDto> createProfile(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @Valid @RequestBody UserProfileRequestDto request) {
        UserProfileResponseDto response = userService.createOrUpdateProfile(principal, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponseDto> updateProfile(
            @AuthenticationPrincipal JwtUserPrincipal principal,
            @Valid @RequestBody UserProfileRequestDto request) {
        UserProfileResponseDto response = userService.createOrUpdateProfile(principal, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponseDto> getProfile(
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        UserProfileResponseDto response = userService.getProfile(principal);
        return ResponseEntity.ok(response);
    }
}
