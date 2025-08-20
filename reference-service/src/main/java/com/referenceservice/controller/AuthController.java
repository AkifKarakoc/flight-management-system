package com.referenceservice.controller;

import com.referenceservice.dto.request.LoginRequest;
import com.referenceservice.dto.response.AuthenticationResponse;
import com.referenceservice.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for authentication operations.
 * Provides endpoints for user login and token management.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationService authenticationService;

    /**
     * Authenticates user and returns JWT token
     *
     * @param loginRequest the login credentials
     * @return authentication response with JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        log.info("Login attempt for username: {}", loginRequest.getUsername());

        AuthenticationResponse response = authenticationService.authenticate(loginRequest);

        log.info("Successful login for username: {}", loginRequest.getUsername());
        return ResponseEntity.ok(response);
    }

    /**
     * Validates JWT token
     *
     * @param token the JWT token to validate
     * @return validation result
     */
    @PostMapping("/validate")
    public ResponseEntity<Boolean> validateToken(@RequestParam String token) {
        log.debug("Token validation request received");

        boolean isValid = authenticationService.validateToken(token);
        return ResponseEntity.ok(isValid);
    }

    /**
     * Refreshes JWT token following reference-service patterns
     *
     * @param token the current JWT token
     * @return new authentication response with refreshed token
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refreshToken(@RequestParam String token) {
        log.debug("Token refresh request received");

        AuthenticationResponse response = authenticationService.refreshToken(token);

        log.info("Token refreshed successfully");
        return ResponseEntity.ok(response);
    }
}