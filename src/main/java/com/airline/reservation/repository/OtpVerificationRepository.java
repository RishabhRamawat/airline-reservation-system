package com.airline.reservation.repository;

import com.airline.reservation.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository for OTP verification persistence operations.
 */
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {

    // Returns the most recent OTP for a user to validate during verification.
    Optional<OtpVerification> findTopByUserIdOrderByCreatedAtDesc(Long userId);
}
