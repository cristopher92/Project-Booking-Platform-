package com.deidda.booking_platform.service.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CurrentUserServiceTest {

    private final CurrentUserService currentUserService = new CurrentUserService();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void returnsCurrentIdAndAdminAuthorityFromJwtContext() {
        setAuthentication("42", "ROLE_USER", "ROLE_ADMIN");

        assertEquals(42L, currentUserService.getCurrentUserId());
        assertTrue(currentUserService.isAdmin());
    }

    @Test
    void doesNotTreatHostAsAdmin() {
        setAuthentication("42", "ROLE_USER", "ROLE_HOST");

        assertFalse(currentUserService.isAdmin());
    }

    @Test
    void returnsFalseWithoutAuthenticationAndDoesNotQueryAnything() {
        assertFalse(currentUserService.isAdmin());
        assertThrows(IllegalStateException.class, currentUserService::getCurrentUserId);
    }

    private void setAuthentication(String subject, String... authorities) {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(subject)
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new JwtAuthenticationToken(jwt, Arrays.stream(authorities)
                        .map(SimpleGrantedAuthority::new)
                        .toList())
        );
    }
}
