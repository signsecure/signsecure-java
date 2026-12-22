package com.signsecure.model;

/**
 * Response from generating a download URL ({@code GET /envelopes/{envelopeId}/file}).
 *
 * @param url       the presigned download URL
 * @param expiresIn seconds until the URL expires
 * @param fileName  the file name
 */
public record DownloadUrlResponse(
        String url,
        Integer expiresIn,
        String fileName
) {
}
