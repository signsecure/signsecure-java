package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * The wire representation of the API error envelope: {@code { code, message, details?, requestId,
 * timestamp }}. This is the parsed JSON body; the thrown exception
 * ({@link com.signsecure.exception.ApiError}) wraps this data alongside the HTTP status.
 *
 * @param code      machine-readable error code (e.g. {@code VALIDATION_ERROR})
 * @param message   human-readable explanation
 * @param details   structured context whose shape varies by {@code code} (may be {@code null})
 * @param requestId unique request identifier for support (e.g. {@code req_abc123})
 * @param timestamp ISO-8601 timestamp of the error
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorBody(
        String code,
        String message,
        Map<String, Object> details,
        String requestId,
        OffsetDateTime timestamp
) {
}
