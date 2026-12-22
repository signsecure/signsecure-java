package com.signsecure.model;

import java.util.List;

/**
 * Response from saving form fields ({@code POST /envelopes/{envelopeId}/fields}).
 *
 * @param message a human-readable status message
 * @param fields  the fields now on the envelope
 * @param total   the total number of fields
 */
public record SaveFieldsResponse(
        String message,
        List<FormField> fields,
        Integer total
) {
}
