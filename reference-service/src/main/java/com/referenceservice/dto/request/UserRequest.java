package com.referenceservice.dto.request;

import com.referenceservice.entity.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for User creation and update requests.
 * Contains validation rules for user input following reference-service patterns.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {

    /**
     * Username for the user account
     * Must be unique across the system
     */
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    /**
     * User email address
     * Must be unique and valid format
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;

    /**
     * User password (will be encoded before storage)
     * Required for new users, optional for updates
     */
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String password;

    /**
     * Full display name of the user
     */
    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    /**
     * User role in the system
     */
    @NotNull(message = "Role is required")
    private UserRole role;

    /**
     * Active status of the user
     * Defaults to true if not specified
     */
    @Builder.Default
    private Boolean active = true;
}