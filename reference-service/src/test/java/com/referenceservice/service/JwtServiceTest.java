package com.referenceservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String BASE64_SECRET =
            "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", BASE64_SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3_600_000L);

        userDetails = User.withUsername("admin")
                .password("pw")
                .roles("ADMIN")
                .build();
    }

    @Test
    void generateTokenReturnsNonBlankToken() {
        String token = jwtService.generateToken(userDetails);

        assertThat(token).isNotBlank();
    }

    @Test
    void extractUsernameReturnsTheSubject() {
        String token = jwtService.generateToken(userDetails);

        assertThat(jwtService.extractUsername(token)).isEqualTo("admin");
    }

    @Test
    void extractRoleReturnsTheAssignedAuthority() {
        String token = jwtService.generateToken(userDetails);

        assertThat(jwtService.extractRole(token)).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void tokenIsValidForTheUserItWasGeneratedFor() {
        String token = jwtService.generateToken(userDetails);

        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
    }

    @Test
    void expiredTokenIsNotValid() {
        JwtService expiredJwtService = new JwtService();
        ReflectionTestUtils.setField(expiredJwtService, "secretKey", BASE64_SECRET);
        ReflectionTestUtils.setField(expiredJwtService, "jwtExpiration", -1_000L);

        String expiredToken = expiredJwtService.generateToken(userDetails);

        assertThat(expiredToken).isNotBlank();
        // jjwt rejects expired tokens while parsing, so the service surfaces a RuntimeException
        assertThatThrownBy(() -> expiredJwtService.isTokenValid(expiredToken, userDetails))
                .isInstanceOf(RuntimeException.class);
    }
}
