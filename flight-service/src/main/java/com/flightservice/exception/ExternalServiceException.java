package com.flightservice.exception;

/**
 * Thrown when a downstream external service (e.g. reference-service)
 * is unavailable or returns an unexpected error.
 */
public class ExternalServiceException extends RuntimeException {
    public ExternalServiceException(String message) {
        super(message);
    }

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
