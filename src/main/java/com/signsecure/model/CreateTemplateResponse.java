package com.signsecure.model;

import java.time.OffsetDateTime;

/**
 * Response from creating a template ({@code POST /templates}). Carries the presigned
 * {@link #upload()} configuration for uploading the PDF to S3.
 *
 * @param id              the created template's id
 * @param name            the template name
 * @param fileName        the PDF file name
 * @param fileKey         the storage key for the PDF
 * @param upload          the presigned S3 upload configuration
 * @param expiresIn       seconds until the upload URL expires
 * @param maxFileSize     maximum file size in bytes
 * @param createdAt       creation timestamp
 * @param recipientsCount number of recipient placeholders on the template
 */
public record CreateTemplateResponse(
        String id,
        String name,
        String fileName,
        String fileKey,
        PresignedPostUpload upload,
        Integer expiresIn,
        Integer maxFileSize,
        OffsetDateTime createdAt,
        Integer recipientsCount
) {
}
