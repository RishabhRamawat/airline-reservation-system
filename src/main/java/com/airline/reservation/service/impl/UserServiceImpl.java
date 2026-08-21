package com.airline.reservation.service.impl;

import com.airline.reservation.dto.user.UserProfileRequestDto;
import com.airline.reservation.dto.user.UserProfileResponseDto;
import com.airline.reservation.entity.User;
import com.airline.reservation.enums.Role;
import com.airline.reservation.repository.UserRepository;
import com.airline.reservation.security.JwtUserPrincipal;
import com.airline.reservation.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

/**
 * Implementation of UserService managing Airline domain user profiles.
 * Links profiles strictly via authUserId derived from the authenticated JWT principal.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserProfileResponseDto createOrUpdateProfile(JwtUserPrincipal principal, UserProfileRequestDto request) {
        log.info("Processing profile creation/update for authenticated user");

        String authUserId = principal.getAuthUserId();
        String email = principal.getEmail();
        Role role = resolveRole(principal.getRole());

        User user = userRepository.findByAuthUserId(authUserId)
                .map(existing -> {
                    existing.setFirstName(request.firstName());
                    existing.setLastName(request.lastName());
                    existing.setPhoneNumber(request.phoneNumber());
                    existing.setEmail(email);
                    existing.setRole(role);
                    return existing;
                })
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setAuthUserId(authUserId);
                    newUser.setEmail(email);
                    newUser.setFirstName(request.firstName());
                    newUser.setLastName(request.lastName());
                    newUser.setPhoneNumber(request.phoneNumber());
                    newUser.setRole(role);
                    return newUser;
                });

        User savedUser = userRepository.save(user);
        return mapToResponseDto(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponseDto getProfile(JwtUserPrincipal principal) {
        log.info("Fetching profile for authenticated user");

        User user = userRepository.findByAuthUserId(principal.getAuthUserId())
                .orElseThrow(() -> new NoSuchElementException("User profile not found. Please complete your profile."));

        return mapToResponseDto(user);
    }

    private Role resolveRole(String roleName) {
        if (roleName != null) {
            try {
                return Role.valueOf(roleName);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return Role.USER;
    }

    private UserProfileResponseDto mapToResponseDto(User user) {
        return new UserProfileResponseDto(
                user.getId(),
                user.getAuthUserId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
