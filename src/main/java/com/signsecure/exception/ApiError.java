package com.signsecure.exception;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * Thrown for any non-2xx HTTP response. Carries the parsed error envelope
 * ({@code { code, message, details?, requestId, timestamp }}) alongside the HTTP status code.
 *
 * <p>The status-specific subclasses ({@link AuthenticationError}, {@link PermissionError},
 * {@link NotFoundError}, {@link ValidationError}, {@link ConflictError}, {@link RateLimitError},
 * {@link ServerError}) are raised for their respective statuses; a plain {@code ApiError} is raised
 * for unmapped statuses.</p>
 */
public class ApiError extends SignSecureError {

    private final int statusCode;
    private final String code;
    private final Map<String, Object> details;
    private final String requestId;
    private final OffsetDateTime timestamp;

    /**
     * Creates an API error.
     *
     * @param statusCode the HTTP status code
     * @param code       the machine-readable error code (may be {@code null})
     * @param message    the human-readable message
     * @param details    the structured details (may be {@code null})
     * @param requestId  the request id (may be {@code null})
     * @param timestamp  the error timestamp (may be {@code null})
     */
    public ApiError(int statusCode, String code, String message,
                    Map<String, Object> details, String requestId, OffsetDateTime timestamp) {
        super(buildMessage(statusCode, code, message, requestId));
        this.statusCode = statusCode;
        this.code = code;
        this.details = details;
        this.requestId = requestId;
        this.timestamp = timestamp;
    }

    private static String buildMessage(int statusCode, String code, String message, String requestId) {
        StringBuilder sb = new StringBuilder();
        sb.append("HTTP ").append(statusCode);
        if (code != null) {
            sb.append(" [").append(code).append(']');
        }
        if (message != null) {
            sb.append(": ").append(message);
        }
        if (requestId != null) {
            sb.append(" (requestId=").append(requestId).append(')');
        }
        return sb.toString();
    }

    /** @return the HTTP status code. */
    public int statusCode() {
        return statusCode;
    }

    /** @return the machine-readable error code (e.g. {@code VALIDATION_ERROR}), or {@code null}. */
    public String code() {
        return code;
    }

    /** @return the raw structured details, or {@code null} if absent. */
    public Map<String, Object> details() {
        return details;
    }

    /** @return the request id for support, or {@code null}. */
    public String requestId() {
        return requestId;
    }

    /** @return the error timestamp, or {@code null}. */
    public OffsetDateTime timestamp() {
        return timestamp;
    }

    /**
     * Convenience accessor for {@code VALIDATION_ERROR} field errors, i.e.
     * {@code details.validation.fieldErrors} (a map of field name to a list of messages).
     *
     * @return the field-errors map, or {@code null} if not present in this error's details
     */
    @SuppressWarnings("unchecked")
    public Map<String, List<String>> fieldErrors() {
        if (details == null) {
            return null;
        }
        Object validation = details.get("validation");
        if (validation instanceof Map<?, ?> v) {
            Object fieldErrors = v.get("fieldErrors");
            if (fieldErrors instanceof Map<?, ?> fe) {
                return (Map<String, List<String>>) fe;
            }
        }
        return null;
    }
}
