package com.signsecure.exception;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Raised on HTTP 403 that is not a usage-limit breach — the key is disabled, expired, lacks
 * permissions, or does not own the resource. Not retryable. (Usage-limit 403s are surfaced as
 * {@link RateLimitError} instead.)
 */
public class PermissionError extends ApiError {

    /**
     * Creates a permission error.
     *
     * @param statusCode the HTTP status code (403)
     * @param code       the machine-readable error code
     * @param message    the human-readable message
     * @param details    the structured details (may be {@code null})
     * @param requestId  the request id (may be {@code null})
     * @param timestamp  the error timestamp (may be {@code null})
     */
    public PermissionError(int statusCode, String code, String message,
                           Map<String, Object> details, String requestId, OffsetDateTime timestamp) {
        super(statusCode, code, message, details, requestId, timestamp);
    }
}
