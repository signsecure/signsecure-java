package com.signsecure.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * A full template as returned by {@code GET /templates/{templateId}}.
 *
 * @param id          the template id
 * @param name        the template name
 * @param description the template description
 * @param fileName    the PDF file name
 * @param fileSize    the PDF file size in bytes
 * @param status      the template status
 * @param recipients  the recipient placeholders
 * @param workflow    the workflow settings
 * @param usageCount  how many times the template has been used
 * @param lastUsedAt  when the template was last used
 * @param createdAt   creation timestamp
 * @param updatedAt   last-update timestamp
 * @param formFields  template fields with sender or recipient assignments
 */
public record Template(
        String id,
        String name,
        String description,
        String fileName,
        Integer fileSize,
        TemplateStatus status,
        List<Recipient> recipients,
        WorkflowConfig workflow,
        Integer usageCount,
        OffsetDateTime lastUsedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        List<Map<String, Object>> formFields
) {
    public Template(String id, String name, String description, String fileName, Integer fileSize,
                    TemplateStatus status, List<Recipient> recipients, WorkflowConfig workflow,
                    Integer usageCount, OffsetDateTime lastUsedAt, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this(id, name, description, fileName, fileSize, status, recipients, workflow, usageCount,
                lastUsedAt, createdAt, updatedAt, null);
    }
}
