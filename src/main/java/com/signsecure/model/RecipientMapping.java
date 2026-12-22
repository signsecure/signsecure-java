package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Maps a template recipient placeholder to a concrete recipient when creating an envelope from a
 * template ({@code POST /templates/{templateId}/documents}).
 *
 * @param templateRecipientId the id of the template recipient placeholder (required)
 * @param name                the concrete recipient's name (required)
 * @param email               the concrete recipient's email (optional when a phone is provided)
 * @param phone               E.164 phone (optional when an email is provided)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RecipientMapping(
        String templateRecipientId,
        String name,
        String email,
        String phone
) {
    /**
     * Creates a mapping with just the required fields.
     *
     * @param templateRecipientId the template recipient placeholder id
     * @param name                the concrete recipient's name
     */
    public RecipientMapping(String templateRecipientId, String name) {
        this(templateRecipientId, name, null, null);
    }
}
