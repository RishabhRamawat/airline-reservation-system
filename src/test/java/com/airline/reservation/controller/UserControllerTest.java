package com.airline.reservation.controller;

import com.airline.reservation.dto.user.UserProfileRequestDto;
import com.airline.reservation.dto.user.UserProfileResponseDto;
import com.airline.reservation.enums.Role;
import com.airline.reservation.security.JwtUserPrincipal;
import com.airline.reservation.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    @DisplayName("Should create profile using authenticated principal")
    void shouldCreateProfile() {
        String authUserId = UUID.randomUUID().toString();
        JwtUserPrincipal principal = new JwtUserPrincipal(authUserId, "test@airline.com", "USER");
        UserProfileRequestDto request = new UserProfileRequestDto("John", "Doe", "+1234567890");
        UserProfileResponseDto expected = new UserProfileResponseDto(
                1L, authUserId, "test@airline.com", "John", "Doe", "+1234567890", Role.USER,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(userService.createOrUpdateProfile(principal, request)).thenReturn(expected);

        ResponseEntity<UserProfileResponseDto> response = userController.createProfile(principal, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("John", response.getBody().firstName());
        verify(userService).createOrUpdateProfile(principal, request);
    }

    @Test
    @DisplayName("Should update profile using authenticated principal")
    void shouldUpdateProfile() {
        String authUserId = UUID.randomUUID().toString();
        JwtUserPrincipal principal = new JwtUserPrincipal(authUserId, "test@airline.com", "USER");
        UserProfileRequestDto request = new UserProfileRequestDto("Jane", "Doe", "+9876543210");
        UserProfileResponseDto expected = new UserProfileResponseDto(
                1L, authUserId, "test@airline.com", "Jane", "Doe", "+9876543210", Role.USER,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(userService.createOrUpdateProfile(principal, request)).thenReturn(expected);

        ResponseEntity<UserProfileResponseDto> response = userController.updateProfile(principal, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Jane", response.getBody().firstName());
        verify(userService).createOrUpdateProfile(principal, request);
    }

    @Test
    @DisplayName("Should get profile using authenticated principal")
    void shouldGetProfile() {
        String authUserId = UUID.randomUUID().toString();
        JwtUserPrincipal principal = new JwtUserPrincipal(authUserId, "test@airline.com", "USER");
        UserProfileResponseDto expected = new UserProfileResponseDto(
                1L, authUserId, "test@airline.com", "John", "Doe", "+1234567890", Role.USER,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(userService.getProfile(principal)).thenReturn(expected);

        ResponseEntity<UserProfileResponseDto> response = userController.getProfile(principal);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("John", response.getBody().firstName());
        verify(userService).getProfile(principal);
    }
}
