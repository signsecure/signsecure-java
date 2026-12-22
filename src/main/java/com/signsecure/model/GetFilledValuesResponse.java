package com.signsecure.model;

import java.util.List;

/**
 * Response from getting filled field values ({@code GET /envelopes/{envelopeId}/fields/values}).
 * Uses a flat {@code total} count rather than a {@link PageInfo}; this endpoint is not auto-paged.
 *
 * @param items the filled values
 * @param total the total number of filled values
 */
public record GetFilledValuesResponse(
        List<FilledValue> items,
        Integer total
) {
}
