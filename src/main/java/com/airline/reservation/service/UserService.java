package com.airline.reservation.service;

import com.airline.reservation.dto.user.UserProfileRequestDto;
import com.airline.reservation.dto.user.UserProfileResponseDto;
import com.airline.reservation.security.JwtUserPrincipal;

/**
 * Service contract for Airline user profile management.
 */
public interface UserService {

    /**
     * Creates or updates an Airline user profile using the authenticated JWT identity.
     *
     * @param principal authenticated JWT principal
     * @param request profile details (firstName, lastName, phoneNumber)
     * @return updated user profile
     */
    UserProfileResponseDto createOrUpdateProfile(JwtUserPrincipal principal, UserProfileRequestDto request);

    /**
     * Retrieves the Airline user profile for the authenticated identity.
     *
     * @param principal authenticated JWT principal
     * @return user profile
     */
    UserProfileResponseDto getProfile(JwtUserPrincipal principal);
}
