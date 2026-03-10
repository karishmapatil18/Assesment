package com.assessment.devicenotes.exception;

/**
 * Thrown when request-level business validation fails.
 * Maps to HTTP 400 in the global exception handler.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
