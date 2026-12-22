package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Whether recipients act in order or simultaneously.
 *
 * <p>Unrecognized values are mapped to {@link #UNKNOWN}.</p>
 */
public enum WorkflowMode {
    /** Recipients act one after another, in {@code order}. */
    SEQUENTIAL("sequential"),
    /** All recipients can act at the same time. */
    PARALLEL("parallel"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    WorkflowMode(String wire) {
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
    public static WorkflowMode fromValue(String value) {
        if (value != null) {
            for (WorkflowMode v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
