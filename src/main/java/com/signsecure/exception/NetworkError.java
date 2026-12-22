package com.signsecure.exception;

/**
 * Raised on a transport-level failure with no HTTP response — connection refused, DNS failure,
 * connection reset, etc. Retryable on GET requests.
 */
public class NetworkError extends SignSecureError {

    /**
     * Creates a network error.
     *
     * @param message the detail message
     * @param cause   the underlying I/O cause
     */
    public NetworkError(String message, Throwable cause) {
        super(message, cause);
    }
}
