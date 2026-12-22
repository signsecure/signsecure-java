package com.signsecure.model;

import java.time.OffsetDateTime;

/**
 * A single filled form-field value ({@code GET /envelopes/{envelopeId}/fields/values}).
 *
 * @param id          the filled-value record id
 * @param fieldId     the id of the form field this value belongs to
 * @param recipientId the id of the recipient who filled it
 * @param value       the filled value (untyped — string, number, boolean, etc.)
 * @param filledAt    when the value was filled
 */
public record FilledValue(
        String id,
        String fieldId,
        String recipientId,
        Object value,
        OffsetDateTime filledAt
) {
}
