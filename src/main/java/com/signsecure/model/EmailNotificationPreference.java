package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Controls when email notifications are sent to recipients.
 *
 * <p>Defaults to {@link #ALL} on the server when omitted. Unrecognized values are mapped to
 * {@link #UNKNOWN}.</p>
 */
public enum EmailNotificationPreference {
    /** Emails at every step (signing requests, next signer, reminders, completion). */
    ALL("all"),
    /** Only email when the envelope is fully completed. */
    COMPLETION_ONLY("completion_only"),
    /** No email notifications sent to recipients. */
    NONE("none"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    EmailNotificationPreference(String wire) {
        this.wire = wire;
    }

    /** @return the exact JSON wire value for this constant. */
    @JsonValue
    public String rawValue() {
        return wire;
    }

    /**
     * Parses a wire value, mapping unrecognized values to {@link #UNKNOWN}.
     *
     * @param value the JSON string value
     * @return the matching constant, or {@link #UNKNOWN}
     */
    @JsonCreator
    public static EmailNotificationPreference fromValue(String value) {
        if (value != null) {
            for (EmailNotificationPreference v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
