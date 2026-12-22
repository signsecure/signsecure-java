package com.signsecure.exception;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Raised on HTTP 404 — the requested resource does not exist. Not retryable.
 */
public class NotFoundError extends ApiError {

    /**
     * Creates a not-found error.
     *
     * @param statusCode the HTTP status code (404)
     * @param code       the machine-readable error code
     * @param message    the human-readable message
     * @param details    the structured details (may be {@code null})
     * @param requestId  the request id (may be {@code null})
     * @param timestamp  the error timestamp (may be {@code null})
     */
    public NotFoundError(int statusCode, String code, String message,
                         Map<String, Object> details, String requestId, OffsetDateTime timestamp) {
        super(statusCode, code, message, details, requestId, timestamp);
    }
}
