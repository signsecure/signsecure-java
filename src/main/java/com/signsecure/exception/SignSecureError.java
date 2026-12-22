package com.signsecure.exception;

/**
 * Base class for every exception thrown by the SignSecure SDK. Unchecked so callers can choose where
 * to handle it.
 *
 * <p>Concrete subclasses fall into three groups: {@link ApiError} (and its status-specific
 * subclasses) for non-2xx HTTP responses, {@link NetworkError} for transport failures, and
 * {@link TimeoutError} for per-request timeouts.</p>
 */
public class SignSecureError extends RuntimeException {

    /**
     * Creates an error with a message.
     *
     * @param message the detail message
     */
    public SignSecureError(String message) {
        super(message);
    }

    /**
     * Creates an error with a message and cause.
     *
     * @param message the detail message
     * @param cause   the underlying cause
     */
    public SignSecureError(String message, Throwable cause) {
        super(message, cause);
    }
}
