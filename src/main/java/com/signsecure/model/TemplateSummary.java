package com.signsecure.model;

import java.time.OffsetDateTime;

/**
 * A condensed template record as returned in {@code GET /templates} list results.
 *
 * @param id              the template id
 * @param name            the template name
 * @param description     the template description
 * @param fileName        the PDF file name
 * @param status          the template status
 * @param usageCount      how many times the template has been used
 * @param recipientsCount the number of recipient placeholders
 * @param createdAt       creation timestamp
 * @param updatedAt       last-update timestamp
 */
public record TemplateSummary(
        String id,
        String name,
        String description,
        String fileName,
        TemplateStatus status,
        Integer usageCount,
        Integer recipientsCount,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
