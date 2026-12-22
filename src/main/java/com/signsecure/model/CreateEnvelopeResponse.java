package com.signsecure.model;

import java.time.OffsetDateTime;

/**
 * Response from creating an envelope ({@code POST /envelopes}). Carries the presigned
 * {@link #upload()} configuration for uploading the PDF to S3.
 *
 * @param id              the created envelope's id
 * @param title           the envelope title
 * @param fileName        the PDF file name
 * @param status          the initial status (e.g. {@code draft})
 * @param fileKey         the storage key for the PDF
 * @param upload          the presigned S3 upload configuration
 * @param expiresIn       seconds until the upload URL expires (e.g. 3600)
 * @param maxFileSize     maximum file size in bytes (e.g. 10485760 = 10 MB)
 * @param createdAt       creation timestamp
 * @param recipientsAdded number of recipients attached at creation time
 */
public record CreateEnvelopeResponse(
        String id,
        String title,
        String fileName,
        String status,
        String fileKey,
        PresignedPostUpload upload,
        Integer expiresIn,
        Integer maxFileSize,
        OffsetDateTime createdAt,
        Integer recipientsAdded
) {
}
