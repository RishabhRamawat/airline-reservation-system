package com.airline.reservation.service;

import com.airline.reservation.dto.user.UserProfileRequestDto;
import com.airline.reservation.dto.user.UserProfileResponseDto;
import com.airline.reservation.entity.User;
import com.airline.reservation.enums.Role;
import com.airline.reservation.repository.UserRepository;
import com.airline.reservation.security.JwtUserPrincipal;
import com.airline.reservation.service.impl.UserServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    @DisplayName("Should create new User profile when none exists for the authenticated authUserId")
    void shouldCreateNewUserProfile() {
        String authUserId = UUID.randomUUID().toString();
        String email = "pilot@airline.com";
        JwtUserPrincipal principal = new JwtUserPrincipal(authUserId, email, "USER");
        UserProfileRequestDto request = new UserProfileRequestDto("John", "Doe", "+1234567890");

        when(userRepository.findByAuthUserId(authUserId)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserProfileResponseDto response = userService.createOrUpdateProfile(principal, request);

        assertNotNull(response);
        assertEquals(authUserId, response.authUserId());
        assertEquals(email, response.email());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals("+1234567890", response.phoneNumber());
        assertEquals(Role.USER, response.role());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals(authUserId, saved.getAuthUserId());
        assertEquals("John", saved.getFirstName());
        assertEquals("Doe", saved.getLastName());
        assertEquals("+1234567890", saved.getPhoneNumber());
    }

    @Test
    @DisplayName("Should update existing User profile when one exists for the authenticated authUserId")
    void shouldUpdateExistingUserProfile() {
        String authUserId = UUID.randomUUID().toString();
        String email = "pilot@airline.com";
        JwtUserPrincipal principal = new JwtUserPrincipal(authUserId, email, "ADMIN");
        UserProfileRequestDto request = new UserProfileRequestDto("Jane", "Smith", "+9876543210");

        User existing = new User();
        existing.setId(5L);
        existing.setAuthUserId(authUserId);
        existing.setEmail(email);
        existing.setFirstName("OldFirst");
        existing.setLastName("OldLast");
        existing.setPhoneNumber("+1111111111");
        existing.setRole(Role.USER);

        when(userRepository.findByAuthUserId(authUserId)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);

        UserProfileResponseDto response = userService.createOrUpdateProfile(principal, request);

        assertNotNull(response);
        assertEquals("Jane", response.firstName());
        assertEquals("Smith", response.lastName());
        assertEquals("+9876543210", response.phoneNumber());
        assertEquals(Role.ADMIN, response.role());
        verify(userRepository).save(existing);
    }

    @Test
    @DisplayName("Should retrieve profile for authenticated user")
    void shouldGetProfile() {
        String authUserId = UUID.randomUUID().toString();
        JwtUserPrincipal principal = new JwtUserPrincipal(authUserId, "test@airline.com", "USER");

        User user = new User();
        user.setId(2L);
        user.setAuthUserId(authUserId);
        user.setEmail("test@airline.com");
        user.setFirstName("Alex");
        user.setLastName("Turner");
        user.setPhoneNumber("+123456789");
        user.setRole(Role.USER);

        when(userRepository.findByAuthUserId(authUserId)).thenReturn(Optional.of(user));

        UserProfileResponseDto response = userService.getProfile(principal);

        assertNotNull(response);
        assertEquals("Alex", response.firstName());
        assertEquals("Turner", response.lastName());
    }

    @Test
    @DisplayName("Should throw NoSuchElementException when profile not found")
    void shouldThrowWhenProfileNotFound() {
        String authUserId = UUID.randomUUID().toString();
        JwtUserPrincipal principal = new JwtUserPrincipal(authUserId, "test@airline.com", "USER");

        when(userRepository.findByAuthUserId(authUserId)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> userService.getProfile(principal));
    }
}
