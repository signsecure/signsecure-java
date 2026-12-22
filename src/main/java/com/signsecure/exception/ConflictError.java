package com.signsecure.exception;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Raised on HTTP 409 — a duplicate entry or constraint violation. Not retryable.
 */
public class ConflictError extends ApiError {

    /**
     * Creates a conflict error.
     *
     * @param statusCode the HTTP status code (409)
     * @param code       the machine-readable error code
     * @param message    the human-readable message
     * @param details    the structured details (may be {@code null})
     * @param requestId  the request id (may be {@code null})
     * @param timestamp  the error timestamp (may be {@code null})
     */
    public ConflictError(int statusCode, String code, String message,
                         Map<String, Object> details, String requestId, OffsetDateTime timestamp) {
        super(statusCode, code, message, details, requestId, timestamp);
    }
}
