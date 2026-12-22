package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Font style for a form field's rendered value.
 *
 * <p>Unrecognized values are mapped to {@link #UNKNOWN}.</p>
 */
public enum FontStyle {
    /** Normal (upright) style. */
    NORMAL("normal"),
    /** Italic style. */
    ITALIC("italic"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    FontStyle(String wire) {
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
    public static FontStyle fromValue(String value) {
        if (value != null) {
            for (FontStyle v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
