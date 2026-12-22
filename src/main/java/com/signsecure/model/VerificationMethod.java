package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * How a recipient's identity is verified before they can act on an envelope.
 *
 * <p>Unrecognized values are mapped to {@link #UNKNOWN}.</p>
 */
public enum VerificationMethod {
    /** Access via the signing link alone; no additional verification. */
    LINK_ONLY("link_only"),
    /** Recipient must verify via an email challenge. */
    EMAIL_VERIFICATION("email_verification"),
    WHATSAPP_VERIFICATION("whatsapp_verification"),
    EMAIL_OR_WHATSAPP_VERIFICATION("email_or_whatsapp_verification"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    VerificationMethod(String wire) {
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
    public static VerificationMethod fromValue(String value) {
        if (value != null) {
            for (VerificationMethod v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
