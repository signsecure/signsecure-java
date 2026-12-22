package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Request body for {@code POST /envelopes/{envelopeId}/recipients}.
 *
 * @param recipients      the recipients to add (required)
 * @param replaceExisting whether to replace existing recipients rather than append; defaults to
 *                        {@code false} server-side (optional)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AddRecipientsRequest(
        List<RecipientInput> recipients,
        Boolean replaceExisting
) {
    /**
     * Creates a request that appends the given recipients (leaving {@code replaceExisting} unset).
     *
     * @param recipients the recipients to add
     */
    public AddRecipientsRequest(List<RecipientInput> recipients) {
        this(recipients, null);
    }
}
