package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Origin of a {@link CreditTransaction}.
 *
 * <p>Unrecognized values are mapped to {@link #UNKNOWN}.</p>
 */
public enum CreditSource {
    /** Transaction originated from API usage. */
    API("api"),
    /** Transaction originated from billing (purchase, allocation). */
    BILLING("billing"),
    DASHBOARD("dashboard"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    CreditSource(String wire) {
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
    public static CreditSource fromValue(String value) {
        if (value != null) {
            for (CreditSource v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
