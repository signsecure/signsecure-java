package com.signsecure.model;

import java.time.OffsetDateTime;

/**
 * A single envelope as returned by {@code GET /envelopes/{envelopeId}}.
 *
 * @param id        the envelope id
 * @param title     the envelope title
 * @param status    the current lifecycle status
 * @param fileKey   the storage key for the PDF
 * @param createdAt creation timestamp
 * @param updatedAt last-update timestamp
 */
public record Envelope(
        String id,
        String title,
        EnvelopeStatus status,
        String fileKey,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
