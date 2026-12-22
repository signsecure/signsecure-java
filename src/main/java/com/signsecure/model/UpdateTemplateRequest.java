package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

/**
 * Request body for updating a template ({@code PATCH /templates/{templateId}}). All fields optional.
 *
 * @param name        the new name (optional)
 * @param description the new description (optional)
 * @param workflow    the new workflow settings (optional)
 * @param status      archive or restore (optional)
 * @param recipients  replacement template recipients (optional)
 * @param formFields  replacement fields in API format, empty to clear (optional)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UpdateTemplateRequest(
        String name,
        String description,
        WorkflowConfig workflow,
        TemplateStatus status,
        List<RecipientInput> recipients,
        List<Map<String, Object>> formFields
) {
    public UpdateTemplateRequest(String name, String description, WorkflowConfig workflow) {
        this(name, description, workflow, null, null, null);
    }
}
