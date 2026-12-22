package com.signsecure.model;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Signing progress for an envelope ({@code GET /envelopes/{envelopeId}/status}).
 *
 * @param envelopeId      the envelope id
 * @param status          the current lifecycle status
 * @param totalRecipients the total number of recipients
 * @param completedCount  the number that have completed their action
 * @param percentage      completion percentage (0–100)
 * @param recipients      per-recipient progress entries
 */
public record SigningProgress(
        String envelopeId,
        EnvelopeStatus status,
        Integer totalRecipients,
        Integer completedCount,
        Double percentage,
        List<RecipientProgress> recipients
) {
    /**
     * Per-recipient progress entry.
     *
     * @param name     the recipient's display name
     * @param email    the recipient's email
     * @param status   the recipient's completion status
     * @param signedAt when the recipient signed, if applicable
     * @param order    the signing order
     */
    public record RecipientProgress(
            String name,
            String email,
            RecipientStatus status,
            OffsetDateTime signedAt,
            Integer order
    ) {
    }
}
