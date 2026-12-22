package com.signsecure.exception;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Raised on any HTTP 5xx response. Retryable on GET requests.
 *
 * <p>If a 503 response carried a {@code Retry-After} header, {@link #retryAfter()} exposes the
 * requested wait duration.</p>
 */
public class ServerError extends ApiError {

    private final Duration retryAfter;

    /**
     * Creates a server error without a retry-after hint.
     *
     * @param statusCode the HTTP status code (5xx)
     * @param code       the machine-readable error code
     * @param message    the human-readable message
     * @param details    the structured details (may be {@code null})
     * @param requestId  the request id (may be {@code null})
     * @param timestamp  the error timestamp (may be {@code null})
     */
    public ServerError(int statusCode, String code, String message,
                       Map<String, Object> details, String requestId, OffsetDateTime timestamp) {
        this(statusCode, code, message, details, requestId, timestamp, null);
    }

    /**
     * Creates a server error.
     *
     * @param statusCode the HTTP status code (5xx)
     * @param code       the machine-readable error code
     * @param message    the human-readable message
     * @param details    the structured details (may be {@code null})
     * @param requestId  the request id (may be {@code null})
     * @param timestamp  the error timestamp (may be {@code null})
     * @param retryAfter the {@code Retry-After} duration, or {@code null} if not provided
     */
    public ServerError(int statusCode, String code, String message,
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
