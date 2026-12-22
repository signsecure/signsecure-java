package com.signsecure.model;

/**
 * Request body for {@code POST /envelopes/{envelopeId}/send}. Intentionally empty — workflow
 * settings are configured at envelope creation time. Serializes to {@code {}}.
 */
public record SendEnvelopeRequest() {
}
