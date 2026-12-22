package com.signsecure.model;

import java.time.OffsetDateTime;

/**
 * A condensed envelope record as returned in {@code GET /envelopes} list results.
 *
 * @param id               the envelope id
 * @param title            the envelope title
 * @param status           the current lifecycle status
 * @param createdAt        creation timestamp
 * @param updatedAt        last-update timestamp
 * @param totalRecipients  the total number of recipients on the envelope
 * @param completedActions the number of recipients that have completed their action
 */
public record EnvelopeSummary(
        String id,
        String title,
        EnvelopeStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        Integer totalRecipients,
        Integer completedActions
) {
}
