package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Request body for {@code POST /envelopes/{envelopeId}/fields}.
 *
 * <p>Note: unlike {@link AddRecipientsRequest}, {@code replaceExisting} defaults to {@code true}
 * server-side here — saving fields replaces the existing set by default.</p>
 *
 * @param fields          the fields to save (required)
 * @param replaceExisting whether to replace all existing fields; defaults to {@code true}
 *                        server-side (optional)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SaveFieldsRequest(
        List<FormFieldInput> fields,
        Boolean replaceExisting
) {
    /**
     * Creates a request with the default replace-existing behavior (leaving the flag unset).
     *
     * @param fields the fields to save
     */
    public SaveFieldsRequest(List<FormFieldInput> fields) {
        this(fields, null);
    }
}
