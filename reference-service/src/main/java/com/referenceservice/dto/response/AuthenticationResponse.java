package com.referenceservice.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.referenceservice.entity.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for authentication response.
 * Contains JWT token and user information after successful login.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationResponse {

    /**
     * JWT access token
     */
    private String accessToken;

    /**
     * Token type (usually "Bearer")
     */
    @Builder.Default
    private String tokenType = "Bearer";

    /**
     * Token expiration time in milliseconds
     */
    private Long expiresIn;

    /**
     * User information
     */
    private UserInfo user;

    /**
     * Nested class for user information in authentication response
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String username;
        private String email;
        private String fullName;
        private UserRole role;
        private Boolean isSuperAdmin;
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "UTC")
        private LocalDateTime lastLogin;
    }
}