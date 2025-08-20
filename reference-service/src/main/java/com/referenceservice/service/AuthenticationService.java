package com.referenceservice.service;

import com.referenceservice.dto.request.LoginRequest;
import com.referenceservice.dto.response.AuthenticationResponse;
import com.referenceservice.entity.User;
import com.referenceservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service class for authentication operations.
 * Handles user login, token generation, and authentication validation.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Value("${security.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Authenticates user and generates JWT token
     *
     * @param loginRequest the login credentials
     * @return authentication response with JWT token and user info
     * @throws RuntimeException if authentication fails
     */
    @Transactional
    public AuthenticationResponse authenticate(LoginRequest loginRequest) {
        log.debug("Authenticating user: {}", loginRequest.getUsername());

        try {
            // Authenticate user credentials
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // Get user details
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user = userRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + userDetails.getUsername()));

            // Check if user is active
            if (!user.getActive()) {
                log.warn("Attempt to login with inactive user: {}", user.getUsername());
                throw new RuntimeException("User account is deactivated");
            }

            // Generate JWT token
            String token = jwtService.generateToken(userDetails);

            // Update last login timestamp
            updateLastLogin(user.getId());

            log.info("User {} authenticated successfully", user.getUsername());

            // Build response
            return AuthenticationResponse.builder()
                    .accessToken(token)
                    .tokenType("Bearer")
                    .expiresIn(jwtExpiration)
                    .user(AuthenticationResponse.UserInfo.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .email(user.getEmail())
                            .fullName(user.getFullName())
                            .role(user.getRole())
                            .lastLogin(LocalDateTime.now())
                            .build())
                    .build();

        } catch (Exception e) {
            log.error("Authentication failed for user {}: {}", loginRequest.getUsername(), e.getMessage());
            throw new RuntimeException("Invalid username or password");
        }
    }

    /**
     * Validates JWT token
     *
     * @param token the JWT token to validate
     * @return true if token is valid
     */
    public boolean validateToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            User user = userRepository.findByUsernameIgnoreCase(username)
                    .orElse(null);

            if (user == null || !user.getActive()) {
                return false;
            }

            return jwtService.isTokenValid(token, user);

        } catch (Exception e) {
            log.error("Token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Updates the last login timestamp for a user
     *
     * @param userId the user ID
     */
    private void updateLastLogin(Long userId) {
        try {
            userRepository.updateLastLogin(userId, LocalDateTime.now());
            log.debug("Updated last login timestamp for user ID: {}", userId);
        } catch (Exception e) {
            log.warn("Failed to update last login timestamp for user ID {}: {}", userId, e.getMessage());
        }
    }

    /**
     * Extracts user information from JWT token
     *
     * @param token the JWT token
     * @return user information from token
     * @throws RuntimeException if token is invalid or user not found
     */
    public AuthenticationResponse.UserInfo getUserFromToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            User user = userRepository.findByUsernameIgnoreCase(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

            return AuthenticationResponse.UserInfo.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .role(user.getRole())
                    .lastLogin(user.getLastLogin())
                    .build();

        } catch (Exception e) {
            log.error("Failed to extract user from token: {}", e.getMessage());
            throw new RuntimeException("Invalid token");
        }
    }

    /**
     * Refreshes JWT token following reference-service authentication pattern
     *
     * @param token the current JWT token
     * @return new authentication response with refreshed token
     * @throws RuntimeException if token is invalid, expired, or user is inactive
     */
    public AuthenticationResponse refreshToken(String token) {
        log.debug("Refreshing authentication token");

        try {
            // Extract and validate user from current token
            String username = jwtService.extractUsername(token);
            User user = userRepository.findByUsernameIgnoreCase(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

            // Check if user is still active (security check)
            if (!user.getActive()) {
                log.warn("Token refresh denied for inactive user: {}", username);
                throw new RuntimeException("User account is deactivated");
            }

            // Generate new token using JwtService
            String newToken = jwtService.refreshToken(token);

            log.info("Token refreshed successfully for user: {}", username);

            // Build response following same pattern as authenticate()
            return AuthenticationResponse.builder()
                    .accessToken(newToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtExpiration)
                    .user(AuthenticationResponse.UserInfo.builder()
                            .id(user.getId())
                            .username(user.getUsername())
                            .email(user.getEmail())
                            .fullName(user.getFullName())
                            .role(user.getRole())
                            .lastLogin(user.getLastLogin())
                            .build())
                    .build();

        } catch (Exception e) {
            log.error("Token refresh failed: {}", e.getMessage());
            throw new RuntimeException("Failed to refresh token: " + e.getMessage());
        }
    }
}