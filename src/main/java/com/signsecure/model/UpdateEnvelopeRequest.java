package com.signsecure.model;

/**
 * Request body for updating an envelope ({@code PATCH /envelopes/{envelopeId}}). Only the title can
 * be changed.
 *
 * @param title the new envelope title (required)
 */
public record UpdateEnvelopeRequest(
        String title
) {
}
