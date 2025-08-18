package com.referenceservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for user login requests.
 * Contains user credentials for authentication.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    /**
     * Username for authentication
     */
    @NotBlank(message = "Username is required")
    private String username;

    /**
     * Password for authentication
     */
    @NotBlank(message = "Password is required")
    private String password;
}