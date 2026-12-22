package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Request body for duplicating a template ({@code POST /templates/{templateId}/copies}).
 *
 * @param newName an optional name for the copy (optional)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record DuplicateTemplateRequest(
        String newName
) {
}
