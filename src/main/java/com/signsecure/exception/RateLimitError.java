package com.signsecure.exception;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Raised on HTTP 429, or on an HTTP 403 whose message indicates the API-key usage limit was
 * exceeded. Only GET requests returning 429 are retried.
 *
 * <p>If the response carried a {@code Retry-After} header, {@link #retryAfter()} exposes the
 * requested wait duration.</p>
 */
public class RateLimitError extends ApiError {

    private final Duration retryAfter;

    /**
     * Creates a rate-limit error.
     *
     * @param statusCode the HTTP status code (429 or 403)
     * @param code       the machine-readable error code
     * @param message    the human-readable message
     * @param details    the structured details (may be {@code null})
     * @param requestId  the request id (may be {@code null})
     * @param timestamp  the error timestamp (may be {@code null})
     * @param retryAfter the {@code Retry-After} duration, or {@code null} if not provided
     */
    public RateLimitError(int statusCode, String code, String message,
                          Map<String, Object> details, String requestId, OffsetDateTime timestamp,
                          Duration retryAfter) {
        super(statusCode, code, message, details, requestId, timestamp);
        this.retryAfter = retryAfter;
    }

    /** @return the {@code Retry-After} duration to wait before retrying, or {@code null}. */
    public Duration retryAfter() {
        return retryAfter;
    }
}
