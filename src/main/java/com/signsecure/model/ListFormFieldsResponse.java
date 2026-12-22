package com.signsecure.model;

import java.util.List;

/**
 * Response from listing form fields ({@code GET /envelopes/{envelopeId}/fields}). Uses a flat
 * {@code total} count rather than a {@link PageInfo}; this endpoint is not auto-paged.
 *
 * @param items the form fields
 * @param total the total number of fields
 */
public record ListFormFieldsResponse(
        List<FormField> items,
        Integer total
) {
}
