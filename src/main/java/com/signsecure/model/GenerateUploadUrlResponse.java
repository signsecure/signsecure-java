package com.signsecure.model;

/**
 * Response from regenerating an upload URL ({@code POST /envelopes/{envelopeId}/uploads}).
 *
 * @param upload      the presigned S3 upload configuration
 * @param fileKey     the storage key for the PDF
 * @param expiresIn   seconds until the upload URL expires
 * @param maxFileSize maximum file size in bytes
 */
public record GenerateUploadUrlResponse(
        PresignedPostUpload upload,
        String fileKey,
        Integer expiresIn,
        Integer maxFileSize
) {
}
