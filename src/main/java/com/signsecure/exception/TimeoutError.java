package com.signsecure.exception;

/**
 * Raised when a single HTTP attempt exceeds the configured per-request timeout. Retryable on GET requests.
 */
public class TimeoutError extends SignSecureError {

    /**
     * Creates a timeout error.
     *
     * @param message the detail message
     * @param cause   the underlying cause (e.g. an {@code HttpTimeoutException})
     */
    public TimeoutError(String message, Throwable cause) {
        super(message, cause);
    }
}
