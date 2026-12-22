package com.signsecure.exception;

/**
 * Thrown at client-construction time when configuration is invalid — most commonly a missing API key
 * (neither passed explicitly nor available via the {@code SIGNSECURE_API_KEY} environment variable).
 */
public class ConfigurationError extends SignSecureError {

    /**
     * Creates a configuration error with a message.
     *
     * @param message the detail message
     */
    public ConfigurationError(String message) {
        super(message);
    }
}
