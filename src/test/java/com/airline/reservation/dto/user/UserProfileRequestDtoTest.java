package com.airline.reservation.dto.user;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserProfileRequestDtoTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Should pass validation with valid profile fields within limits")
    void shouldPassValidation() {
        UserProfileRequestDto dto = new UserProfileRequestDto("John", "Doe", "+1234567890");
        Set<ConstraintViolation<UserProfileRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Should fail validation when firstName exceeds 50 characters")
    void shouldFailWhenFirstNameExceedsLimit() {
        String longFirstName = "A".repeat(51);
        UserProfileRequestDto dto = new UserProfileRequestDto(longFirstName, "Doe", "+1234567890");
        Set<ConstraintViolation<UserProfileRequestDto>> violations = validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals("First name must not exceed 50 characters", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("Should fail validation when lastName exceeds 50 characters")
    void shouldFailWhenLastNameExceedsLimit() {
        String longLastName = "B".repeat(51);
        UserProfileRequestDto dto = new UserProfileRequestDto("John", longLastName, "+1234567890");
        Set<ConstraintViolation<UserProfileRequestDto>> violations = validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals("Last name must not exceed 50 characters", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("Should fail validation when phoneNumber exceeds 20 characters")
    void shouldFailWhenPhoneNumberExceedsLimit() {
        String longPhone = "1".repeat(21);
        UserProfileRequestDto dto = new UserProfileRequestDto("John", "Doe", longPhone);
        Set<ConstraintViolation<UserProfileRequestDto>> violations = validator.validate(dto);

        assertEquals(1, violations.size());
        assertEquals("Phone number must not exceed 20 characters", violations.iterator().next().getMessage());
    }
}
