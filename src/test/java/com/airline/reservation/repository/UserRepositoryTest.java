package com.airline.reservation.repository;

import com.airline.reservation.entity.User;
import com.airline.reservation.enums.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Should persist and retrieve User profile linked via authUserId")
    void shouldPersistAndRetrieveUserProfile() {
        String authUserId = UUID.randomUUID().toString();
        User user = new User();
        user.setAuthUserId(authUserId);
        user.setEmail("captain@airline.com");
        user.setFirstName("Sarah");
        user.setLastName("Connor");
        user.setPhoneNumber("+1555123456");
        user.setRole(Role.USER);

        User saved = userRepository.saveAndFlush(user);

        Optional<User> found = userRepository.findByAuthUserId(authUserId);
        assertTrue(found.isPresent());
        assertEquals(authUserId, found.get().getAuthUserId());
        assertEquals("Sarah", found.get().getFirstName());
        assertEquals("Connor", found.get().getLastName());
        assertEquals("captain@airline.com", found.get().getEmail());
        assertEquals("+1555123456", found.get().getPhoneNumber());
        assertEquals(Role.USER, found.get().getRole());
        assertNotNull(found.get().getCreatedAt());
        assertNotNull(found.get().getUpdatedAt());
    }
}
