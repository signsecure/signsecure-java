package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Request body for creating an envelope from a template
 * ({@code POST /templates/{templateId}/documents}).
 *
 * @param title            the new envelope's title (required)
 * @param recipientMapping mappings from template placeholders to concrete recipients (required)
 * @param workflow         workflow overrides (optional)
 * @param prefillValues    values for sender-owned fields (optional)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateEnvelopeFromTemplateRequest(
        String title,
        List<RecipientMapping> recipientMapping,
        WorkflowConfig workflow,
        List<TemplatePrefillValue> prefillValues
) {
    public CreateEnvelopeFromTemplateRequest(String title, List<RecipientMapping> recipientMapping,
                                             WorkflowConfig workflow) {
        this(title, recipientMapping, workflow, null);
    }

    /**
     * Creates a request with the required title and recipient mappings.
     *
     * @param title            the new envelope's title
     * @param recipientMapping the recipient mappings
     */
    public CreateEnvelopeFromTemplateRequest(String title, List<RecipientMapping> recipientMapping) {
        this(title, recipientMapping, null);
    }
}
