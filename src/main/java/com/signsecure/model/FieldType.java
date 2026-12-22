package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * The type of an interactive form field placed on an envelope.
 *
 * <p>Unrecognized values are mapped to {@link #UNKNOWN}.</p>
 */
public enum FieldType {
    /** Single-line text input. */
    TEXT("text"),
    /** Multi-line text input. */
    TEXTAREA("textarea"),
    /** Email address input. */
    EMAIL("email"),
    /** Numeric input. */
    NUMBER("number"),
    /** Date input. */
    DATE("date"),
    /** Boolean checkbox. */
    CHECKBOX("checkbox"),
    /** Radio button group (configured via {@code radioGroup}). */
    RADIO("radio"),
    /** Dropdown select (configured via {@code options}). */
    DROPDOWN("dropdown"),
    /** Signature field. */
    SIGNATURE("signature"),
    IMAGE("image"),
    STAMP("stamp"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    FieldType(String wire) {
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
    public static FieldType fromValue(String value) {
        if (value != null) {
            for (FieldType v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
