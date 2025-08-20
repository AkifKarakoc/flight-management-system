package com.referenceservice.dto.response;

import com.referenceservice.entity.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for User response.
 * Contains user information returned by API endpoints following reference-service patterns.
 * Excludes sensitive information like passwords.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    /**
     * Unique identifier for the user
     */
    private Long id;

    /**
     * Username for the user account
     */
    private String username;

    /**
     * User email address
     */
    private String email;

    /**
     * Full display name of the user
     */
    private String fullName;

    /**
     * User role in the system
     */
    private UserRole role;

    /**
     * Active status of the user
     */
    private Boolean active;

    /**
     * Timestamp when the user was created
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp when the user was last updated
     */
    private LocalDateTime updatedAt;

    /**
     * Timestamp of the user's last login
     */
    private LocalDateTime lastLogin;

    /**
     * Indicates if this is the super admin user
     * Computed field based on username
     */
    private Boolean isSuperAdmin;
}