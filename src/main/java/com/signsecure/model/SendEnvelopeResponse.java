package com.signsecure.model;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Response from sending an envelope for signing ({@code POST /envelopes/{envelopeId}/send}).
 *
 * @param message    a human-readable status message
 * @param envelopeId the envelope id
 * @param status     the new status (e.g. {@code pending})
 * @param recipients the recipients, each with a per-recipient {@code actionUrl}
 * @param workflow   the resolved workflow settings
 */
public record SendEnvelopeResponse(
        String message,
        String envelopeId,
        String status,
        List<SentRecipient> recipients,
        Workflow workflow
) {
    /**
     * A recipient entry in a send response.
     *
     * @param id        the recipient id
     * @param name      the recipient's display name
     * @param email     the recipient's email
     * @param role      the recipient role (raw string)
     * @param order     the signing order
     * @param status    the recipient status (raw string)
     * @param actionUrl the per-recipient signing/approval URL
     */
    public record SentRecipient(
            String id,
            String name,
            String email,
            String role,
            Integer order,
            String status,
            String actionUrl
    ) {
    }

    /**
     * Resolved workflow settings echoed back on send.
     *
     * @param mode                  sequential vs. parallel (raw string)
     * @param verificationMethod    the verification method (raw string)
     * @param message               the recipient-facing message
     * @param reminderEveryHours    reminder cadence in hours
     * @param expiresAt             when the envelope expires
     * @param emailNotifications    email notification preference
     * @param whatsappNotifications WhatsApp notification preference
     */
    public record Workflow(
            String mode,
            String verificationMethod,
            String message,
            Double reminderEveryHours,
            OffsetDateTime expiresAt,
            EmailNotificationPreference emailNotifications,
            WhatsappNotificationPreference whatsappNotifications
    ) {
    }
}
