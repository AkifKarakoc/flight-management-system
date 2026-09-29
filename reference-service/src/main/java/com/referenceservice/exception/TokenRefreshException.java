package com.referenceservice.exception;

/**
 * Thrown when a JWT refresh operation fails because the provided
 * token is invalid or expired.
 */
public class TokenRefreshException extends RuntimeException {
    public TokenRefreshException(String message) {
        super(message);
    }
}
