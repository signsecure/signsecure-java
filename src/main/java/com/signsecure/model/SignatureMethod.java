package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * The signature method a recipient must use.
 *
 * <p>{@code electronic} and {@code aadhaar_otp} support both text-based and coordinate-based
 * placement; {@code dsc_usb} requires coordinate-based placement; {@code all} lets the signer
 * choose at signing time. Unrecognized values are mapped to {@link #UNKNOWN}.</p>
 */
public enum SignatureMethod {
    /** Standard electronic signature. */
    ELECTRONIC("electronic"),
    /** Digital Signature Certificate on a USB token. */
    DSC_USB("dsc_usb"),
    /** Aadhaar eSign via OTP. */
    AADHAAR_OTP("aadhaar_otp"),
    /** Signer chooses the method at signing time. */
    ALL("all"),
    /** A value returned by the server that this SDK version does not recognize. */
    UNKNOWN("unknown");

    private final String wire;

    SignatureMethod(String wire) {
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
    public static SignatureMethod fromValue(String value) {
        if (value != null) {
            for (SignatureMethod v : values()) {
                if (value.equals(v.wire)) {
                    return v;
                }
            }
        }
        return UNKNOWN;
    }
}
