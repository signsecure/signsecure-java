package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Controls when WhatsApp notifications are sent to recipients. Only recipients with a {@code phone}
 * set receive WhatsApp messages.
 *
 * <p>Defaults to {@link #NONE} on the server when omitted. Unrecognized values are mapped to
 * {@link #UNKNOWN}.</p>
 */
public enum WhatsappNotificationPreference {
    /** WhatsApp messages at every step (signing requests, next signer, reminders, completion). */
    ALL("all"),
    /** Only send a WhatsApp message when the envelope is fully completed. */
    COMPLETION_ONLY("completion_only"),
    /** No WhatsApp notifications sent to recipients. */
    NONE("none"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    WhatsappNotificationPreference(String wire) {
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
    public static WhatsappNotificationPreference fromValue(String value) {
        if (value != null) {
            for (WhatsappNotificationPreference v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
