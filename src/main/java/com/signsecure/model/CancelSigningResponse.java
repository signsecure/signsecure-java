package com.signsecure.model;

/**
 * Response from cancelling signing ({@code POST /envelopes/{envelopeId}/cancel}).
 *
 * @param message    a human-readable status message
 * @param envelopeId the envelope id
 * @param status     the status after cancellation (always {@code rejected})
 */
public record CancelSigningResponse(
        String message,
        String envelopeId,
        String status
) {
}
