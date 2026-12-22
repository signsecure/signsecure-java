package com.signsecure.model;

import java.time.OffsetDateTime;

/**
 * Response from updating an envelope's title ({@code PATCH /envelopes/{envelopeId}}).
 *
 * @param id        the envelope id
 * @param title     the updated title
 * @param updatedAt the update timestamp
 */
public record UpdateEnvelopeResponse(
        String id,
        String title,
        OffsetDateTime updatedAt
) {
}
