package com.deidda.booking_platform;

import com.deidda.booking_platform.entity.User;
import com.deidda.booking_platform.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PasswordEncoderTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldMatchAdminPasswordFromDatabase() {
        User admin = userRepository.findByEmail("admin@admin.com")
                .orElseThrow();

        boolean matches = passwordEncoder.matches(
                "!Q2w3e4r5t",
                admin.getPassword()
        );

        assertTrue(matches);
    }
}