package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Whether a text-anchored signature is placed above or below the found text.
 *
 * <p>Defaults to {@link #BELOW} on the server when omitted. Unrecognized values are mapped to
 * {@link #UNKNOWN}.</p>
 */
public enum TextPlacementPosition {
    /** Place the signature above the found text. */
    ABOVE("above"),
    /** Place the signature below the found text. */
    BELOW("below"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    TextPlacementPosition(String wire) {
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
    public static TextPlacementPosition fromValue(String value) {
        if (value != null) {
            for (TextPlacementPosition v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
