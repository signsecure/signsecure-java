package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Lifecycle status of an {@link Envelope}.
 *
 * <p>Unrecognized values received from the server are mapped to {@link #UNKNOWN} instead of
 * throwing, so future server-side enum additions never break deserialization. Serializing
 * {@link #UNKNOWN} emits the literal string {@code "unknown"}.</p>
 */
public enum EnvelopeStatus {
    /** Envelope is being prepared; recipients and fields can still be edited. */
    DRAFT("draft"),
    /** An e-stamp is being prepared before signing. */
    ESTAMPING("estamping"),
    /** Envelope has been sent and is awaiting recipient actions. */
    PENDING("pending"),
    /** All required recipients have completed their actions. */
    COMPLETED("completed"),
    /** Signing was cancelled or a recipient rejected the envelope. */
    REJECTED("rejected"),
    /** The signing deadline has passed. */
    EXPIRED("expired"),
    /** Processing failed (e.g. PDF generation error). */
    FAILED("failed"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    EnvelopeStatus(String wire) {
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
    public static EnvelopeStatus fromValue(String value) {
        if (value != null) {
            for (EnvelopeStatus v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
