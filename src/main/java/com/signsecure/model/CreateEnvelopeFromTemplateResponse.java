package com.signsecure.model;

/**
 * Response from creating an envelope from a template
 * ({@code POST /templates/{templateId}/documents}).
 *
 * @param envelopeId the new envelope's id
 * @param message    a human-readable status message
 * @param status     the new envelope's status (e.g. {@code draft})
 */
public record CreateEnvelopeFromTemplateResponse(
        String envelopeId,
        String message,
        String status
) {
}
