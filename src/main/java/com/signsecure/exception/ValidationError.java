package com.signsecure.exception;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Raised on HTTP 400/422 — the request failed validation or was otherwise malformed. Not retryable.
 *
 * <p>For {@code VALIDATION_ERROR} responses, use {@link #fieldErrors()} to inspect per-field
 * messages.</p>
 */
public class ValidationError extends ApiError {

    /**
     * Creates a validation error.
     *
     * @param statusCode the HTTP status code (400 or 422)
     * @param code       the machine-readable error code
     * @param message    the human-readable message
     * @param details    the structured details (may be {@code null})
     * @param requestId  the request id (may be {@code null})
     * @param timestamp  the error timestamp (may be {@code null})
     */
    public ValidationError(int statusCode, String code, String message,
                           Map<String, Object> details, String requestId, OffsetDateTime timestamp) {
        super(statusCode, code, message, details, requestId, timestamp);
    }
}
