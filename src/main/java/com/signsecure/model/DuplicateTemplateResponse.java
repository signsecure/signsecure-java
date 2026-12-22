package com.signsecure.model;

import java.time.OffsetDateTime;

/**
 * Response from duplicating a template ({@code POST /templates/{templateId}/copies}).
 *
 * @param id        the new template's id
 * @param name      the new template's name
 * @param createdAt creation timestamp
 */
public record DuplicateTemplateResponse(
        String id,
        String name,
        OffsetDateTime createdAt
) {
}
