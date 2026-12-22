package com.signsecure.model;

import java.util.List;

/**
 * Response from adding recipients ({@code POST /envelopes/{envelopeId}/recipients}).
 *
 * @param message    a human-readable status message
 * @param recipients the recipients now on the envelope
 */
public record AddRecipientsResponse(
        String message,
        List<Recipient> recipients
) {
}
