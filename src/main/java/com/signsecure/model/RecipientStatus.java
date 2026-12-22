package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Per-recipient completion status.
 *
 * <p>Unrecognized values are mapped to {@link #UNKNOWN}.</p>
 */
public enum RecipientStatus {
    /** Awaiting the recipient's action. */
    PENDING("pending"),
    /** Recipient has signed / completed their action. */
    SIGNED("signed"),
    /** Recipient approved the envelope. */
    APPROVED("approved"),
    /** Recipient rejected the envelope. */
    REJECTED("rejected"),
    /** The signing deadline passed before this recipient acted. */
    EXPIRED("expired"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    RecipientStatus(String wire) {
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
    public static RecipientStatus fromValue(String value) {
        if (value != null) {
            for (RecipientStatus v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
