package com.signsecure.model;

import java.time.OffsetDateTime;

/**
 * Response from updating a template ({@code PATCH /templates/{templateId}}).
 *
 * @param id              the template id
 * @param name            the updated name
 * @param description     the updated description
 * @param recipientsCount the number of recipient placeholders
 * @param updatedAt       the update timestamp
 * @param status          the updated status
 * @param formFieldsCount the number of fields on the updated template
 */
public record UpdateTemplateResponse(
        String id,
        String name,
        String description,
        Integer recipientsCount,
        OffsetDateTime updatedAt,
        TemplateStatus status,
        Integer formFieldsCount
) {
    public UpdateTemplateResponse(String id, String name, String description, Integer recipientsCount,
                                  OffsetDateTime updatedAt) {
        this(id, name, description, recipientsCount, updatedAt, null, null);
    }
}
