package com.signsecure.model;

import java.util.Map;

/**
 * Presigned POST configuration for a direct-to-S3 multipart upload.
 *
 * <p>To upload, POST a {@code multipart/form-data} request to {@link #url()} with every entry of
 * {@link #fields()} appended first (in iteration order), then the file appended last under the form
 * field name {@code "file"}. S3 returns {@code 204} on success.</p>
 *
 * @param url    the S3 endpoint to POST the multipart form to
 * @param fields the form fields to append before the file, in iteration order
 */
public record PresignedPostUpload(
        String url,
        Map<String, String> fields
) {
}
