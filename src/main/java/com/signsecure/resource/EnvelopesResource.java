package com.signsecure.resource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.signsecure.Page;
import com.signsecure.http.HttpTransport;
import com.signsecure.http.QueryParams;
import com.signsecure.model.CancelSigningResponse;
import com.signsecure.model.CreateEnvelopeRequest;
import com.signsecure.model.CreateEnvelopeResponse;
import com.signsecure.model.DownloadUrlResponse;
import com.signsecure.model.Envelope;
import com.signsecure.model.EnvelopeStatus;
import com.signsecure.model.EnvelopeSummary;
import com.signsecure.model.GenerateUploadUrlResponse;
import com.signsecure.model.PresignedPostUpload;
import com.signsecure.model.SendEnvelopeRequest;
import com.signsecure.model.SendEnvelopeResponse;
import com.signsecure.model.SigningProgress;
import com.signsecure.model.UpdateEnvelopeRequest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;

/**
 * Envelope operations: create, list, fetch, update, delete, upload/download the PDF, send for
 * signing, track status, and cancel.
 *
 * <p>Accessed via {@link com.signsecure.SignSecureClient#envelopes()}.</p>
 */
public final class EnvelopesResource {

    private static final String PDF_CONTENT_TYPE = "application/pdf";

    private final HttpTransport transport;

    /**
     * Creates the resource client.
     *
     * @param transport the shared HTTP transport
     */
    public EnvelopesResource(HttpTransport transport) {
        this.transport = transport;
    }

    /**
     * Creates a draft envelope ({@code POST /envelopes}). The returned response carries a presigned
     * {@link PresignedPostUpload}; upload the PDF with {@link #createAndUpload} or by POSTing to the
     * presigned URL yourself.
     *
     * @param request the create request (file name required)
     * @return the created envelope, including the presigned upload configuration
     * @throws com.signsecure.exception.ValidationError     if the request is invalid (400/422)
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public CreateEnvelopeResponse create(CreateEnvelopeRequest request) {
        return transport.post("/envelopes", request, CreateEnvelopeResponse.class);
    }

    /**
     * Lists envelopes with default paging ({@code GET /envelopes}).
     *
     * @return the first {@link Page} of {@link EnvelopeSummary}; use {@link Page#autoPagingIterator()}
     *         to walk all pages
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public Page<EnvelopeSummary> list() {
        return list(null, null, null, null);
    }

    /**
     * Lists envelopes with filtering and paging ({@code GET /envelopes}).
     *
     * @param page   1-indexed page number, or {@code null} for the server default (1)
     * @param limit  page size (1..100), or {@code null} for the server default (50)
     * @param status filter by envelope status, or {@code null} for all
     * @param search free-text search on title, or {@code null}
     * @return the requested {@link Page} of {@link EnvelopeSummary}; the page's auto-pager re-issues
     *         this request with the same filters for subsequent pages
     * @throws com.signsecure.exception.ValidationError     if the query parameters are invalid
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public Page<EnvelopeSummary> list(Integer page, Integer limit, EnvelopeStatus status, String search) {
        QueryParams query = QueryParams.create()
                .add("page", page)
                .add("limit", limit)
                .add("status", status != null ? status.rawValue() : null)
                .add("search", search);
        PagedResponse<EnvelopeSummary> raw = transport.get("/envelopes", query,
                new TypeReference<PagedResponse<EnvelopeSummary>>() {});
        return new Page<>(raw.items(), raw.pageInfo(),
                nextPage -> list(nextPage, limit, status, search));
    }

    /**
     * Fetches a single envelope ({@code GET /envelopes/{envelopeId}}).
     *
     * @param envelopeId the envelope id
     * @return the {@link Envelope}
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public Envelope get(String envelopeId) {
        return transport.get("/envelopes/" + enc(envelopeId), null, Envelope.class);
    }

    /**
     * Updates an envelope's title ({@code PATCH /envelopes/{envelopeId}}).
     *
     * @param envelopeId the envelope id
     * @param request    the update request (title required)
     * @return the updated id, title, and timestamp
     * @throws com.signsecure.exception.ValidationError     if the request is invalid
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public com.signsecure.model.UpdateEnvelopeResponse update(String envelopeId, UpdateEnvelopeRequest request) {
        return transport.patch("/envelopes/" + enc(envelopeId), request,
                com.signsecure.model.UpdateEnvelopeResponse.class);
    }

    /**
     * Convenience overload for {@link #update(String, UpdateEnvelopeRequest)} taking the new title
     * directly.
     *
     * @param envelopeId the envelope id
     * @param title      the new title
     * @return the updated id, title, and timestamp
     * @throws com.signsecure.exception.ValidationError     if the title is invalid
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public com.signsecure.model.UpdateEnvelopeResponse update(String envelopeId, String title) {
        return update(envelopeId, new UpdateEnvelopeRequest(title));
    }

    /**
     * Deletes an envelope ({@code DELETE /envelopes/{envelopeId}}). Returns no content.
     *
     * @param envelopeId the envelope id
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.ValidationError     if the envelope is not in a deletable state
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public void delete(String envelopeId) {
        transport.delete("/envelopes/" + enc(envelopeId));
    }

    /**
     * Regenerates a presigned upload URL for an envelope's PDF
     * ({@code POST /envelopes/{envelopeId}/uploads}). Use this when the original upload URL from
     * {@link #create} has expired.
     *
     * @param envelopeId the envelope id
     * @return a fresh presigned upload configuration
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public GenerateUploadUrlResponse generateUploadUrl(String envelopeId) {
        return transport.post("/envelopes/" + enc(envelopeId) + "/uploads", null,
                GenerateUploadUrlResponse.class);
    }

    /**
     * Generates a presigned download URL for an envelope's PDF
     * ({@code GET /envelopes/{envelopeId}/file}).
     *
     * @param envelopeId the envelope id
     * @return the download URL, its expiry, and the file name
     * @throws com.signsecure.exception.NotFoundError       if no envelope or file is available
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public DownloadUrlResponse getDownloadUrl(String envelopeId) {
        return transport.get("/envelopes/" + enc(envelopeId) + "/file", null, DownloadUrlResponse.class);
    }

    /**
     * Sends an envelope for signing ({@code POST /envelopes/{envelopeId}/send}). Recipients and
     * fields must already be configured.
     *
     * @param envelopeId the envelope id
     * @return the send result, including per-recipient action URLs and the resolved workflow
     * @throws com.signsecure.exception.ValidationError     if the envelope cannot be sent (e.g. no recipients)
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public SendEnvelopeResponse send(String envelopeId) {
        return send(envelopeId, null);
    }

    /**
     * Sends an envelope for signing with an explicit (currently empty) request body
     * ({@code POST /envelopes/{envelopeId}/send}).
     *
     * @param envelopeId the envelope id
     * @param request    the send request, or {@code null} to send an empty body
     * @return the send result
     * @throws com.signsecure.exception.ValidationError     if the envelope cannot be sent
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public SendEnvelopeResponse send(String envelopeId, SendEnvelopeRequest request) {
        return transport.post("/envelopes/" + enc(envelopeId) + "/send", request,
                SendEnvelopeResponse.class);
    }

    /**
     * Fetches signing progress ({@code GET /envelopes/{envelopeId}/status}), including per-recipient
     * status and an overall completion percentage. Poll this after {@link #send}.
     *
     * @param envelopeId the envelope id
     * @return the {@link SigningProgress}
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public SigningProgress getStatus(String envelopeId) {
        return transport.get("/envelopes/" + enc(envelopeId) + "/status", null, SigningProgress.class);
    }

    /**
     * Cancels a pending envelope ({@code POST /envelopes/{envelopeId}/cancel}). The envelope moves to
     * {@code rejected}.
     *
     * @param envelopeId the envelope id
     * @return the cancellation result
     * @throws com.signsecure.exception.ValidationError     if the envelope is not in a cancellable state
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public CancelSigningResponse cancel(String envelopeId) {
        return transport.post("/envelopes/" + enc(envelopeId) + "/cancel", null,
                CancelSigningResponse.class);
    }

    // ----------------------------------------------------------------------------------------
    // createAndUpload convenience helper
    // ----------------------------------------------------------------------------------------

    /**
     * Creates an envelope and uploads its PDF in one call.
     *
     * <p>This calls {@link #create(CreateEnvelopeRequest)} and then performs the presigned
     * multipart POST to S3 with the returned upload configuration. On success it returns the
     * original {@link CreateEnvelopeResponse} (so you keep {@code id}, {@code fileKey}, etc.). If the
     * S3 upload fails the created draft still exists server-side; the thrown error says so, and you
     * can retry the upload via {@link #generateUploadUrl(String)}.</p>
     *
     * @param file    the PDF file to upload
     * @param request the create request; if {@code fileName} is null/blank the file's name is used
     * @return the created envelope
     * @throws com.signsecure.exception.ValidationError     if the create request is invalid
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if create or upload cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if create or upload exceeds the timeout
     * @throws com.signsecure.exception.SignSecureError     if the file cannot be read or S3 rejects it
     */
    public CreateEnvelopeResponse createAndUpload(Path file, CreateEnvelopeRequest request) {
        byte[] bytes = readFile(file);
        String fileName = resolveFileName(request.fileName(), file);
        CreateEnvelopeRequest effective = fileName.equals(request.fileName())
                ? request
                : new CreateEnvelopeRequest(fileName, request.title(), request.recipients(), request.workflow());
        CreateEnvelopeResponse created = create(effective);
        uploadPdf(created.upload(), bytes, fileName, "envelope", created.id());
        return created;
    }

    /**
     * Creates an envelope from in-memory PDF bytes and uploads them in one call.
     *
     * @param fileBytes the PDF content
     * @param request   the create request (file name required)
     * @return the created envelope
     * @throws com.signsecure.exception.ValidationError     if the create request is invalid
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if create or upload cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if create or upload exceeds the timeout
     * @throws com.signsecure.exception.SignSecureError     if S3 rejects the upload
     */
    public CreateEnvelopeResponse createAndUpload(byte[] fileBytes, CreateEnvelopeRequest request) {
        CreateEnvelopeResponse created = create(request);
        uploadPdf(created.upload(), fileBytes, request.fileName(), "envelope", created.id());
        return created;
    }

    // ----------------------------------------------------------------------------------------
    // Shared upload helpers (used by this resource and TemplatesResource)
    // ----------------------------------------------------------------------------------------

    private void uploadPdf(PresignedPostUpload upload, byte[] bytes, String fileName,
                           String resourceKind, String resourceId) {
        uploadPdf(transport, upload, bytes, fileName, resourceKind, resourceId);
    }

    static void uploadPdf(HttpTransport transport, PresignedPostUpload upload, byte[] bytes,
                          String fileName, String resourceKind, String resourceId) {
        if (upload == null || upload.url() == null) {
            throw new com.signsecure.exception.SignSecureError(
                    "The " + resourceKind + " was created (" + resourceId
                            + ") but the server returned no presigned upload; the file was not uploaded.");
        }
        Map<String, String> fields = upload.fields() != null ? upload.fields() : Collections.emptyMap();
        try {
            transport.uploadToS3(upload.url(), fields, bytes, fileName, PDF_CONTENT_TYPE);
        } catch (com.signsecure.exception.SignSecureError e) {
            throw new com.signsecure.exception.SignSecureError(
                    "The " + resourceKind + " was created (" + resourceId
                            + ") but the PDF upload to storage failed: " + e.getMessage()
                            + ". Retry the upload with generateUploadUrl.", e);
        }
    }

    static byte[] readFile(Path file) {
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw new com.signsecure.exception.SignSecureError(
                    "Failed to read file " + file + ": " + e.getMessage(), e);
        }
    }

    static String resolveFileName(String requested, Path file) {
        if (requested != null && !requested.isBlank()) {
            return requested;
        }
        Path name = file.getFileName();
        return name != null ? name.toString() : "document.pdf";
    }

    private static String enc(String pathSegment) {
        return java.net.URLEncoder.encode(pathSegment, java.nio.charset.StandardCharsets.UTF_8)
                .replace("+", "%20");
    }
}
