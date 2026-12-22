package com.signsecure.resource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.signsecure.Page;
import com.signsecure.http.HttpTransport;
import com.signsecure.http.QueryParams;
import com.signsecure.model.CreateEnvelopeFromTemplateRequest;
import com.signsecure.model.CreateEnvelopeFromTemplateResponse;
import com.signsecure.model.CreateTemplateRequest;
import com.signsecure.model.CreateTemplateResponse;
import com.signsecure.model.DuplicateTemplateRequest;
import com.signsecure.model.DuplicateTemplateResponse;
import com.signsecure.model.Template;
import com.signsecure.model.TemplateStatus;
import com.signsecure.model.TemplateSummary;
import com.signsecure.model.UpdateTemplateRequest;
import com.signsecure.model.UpdateTemplateResponse;

import java.nio.file.Path;

/**
 * Template operations: create reusable templates, list/fetch/update/delete them, spin up envelopes
 * from a template, and duplicate templates.
 *
 * <p>Accessed via {@link com.signsecure.SignSecureClient#templates()}.</p>
 */
public final class TemplatesResource {

    private final HttpTransport transport;

    /**
     * Creates the resource client.
     *
     * @param transport the shared HTTP transport
     */
    public TemplatesResource(HttpTransport transport) {
        this.transport = transport;
    }

    /**
     * Creates a template ({@code POST /templates}). Like {@code envelopes.create}, the response
     * carries a presigned upload for the PDF; use {@link #createAndUpload} to create and upload in
     * one step.
     *
     * @param request the create request (name and file name required)
     * @return the created template, including the presigned upload configuration
     * @throws com.signsecure.exception.ValidationError     if the request is invalid
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public CreateTemplateResponse create(CreateTemplateRequest request) {
        return transport.post("/templates", request, CreateTemplateResponse.class);
    }

    /**
     * Lists templates with default paging ({@code GET /templates}).
     *
     * @return the first {@link Page} of {@link TemplateSummary}
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public Page<TemplateSummary> list() {
        return list(null, null, null, null, null, null);
    }

    /**
     * Lists templates with filtering, sorting, and paging ({@code GET /templates}).
     *
     * @param page      1-indexed page number, or {@code null} for the server default (1)
     * @param limit     page size (1..100), or {@code null} for the server default (50)
     * @param status    filter by status ({@link TemplateStatus#ACTIVE}/{@link TemplateStatus#ARCHIVED}), or {@code null}
     * @param search    free-text search on name, or {@code null}
     * @param sortBy    sort key: {@code name}, {@code createdAt}, or {@code usageCount}, or {@code null}
     * @param sortOrder sort direction: {@code asc} or {@code desc}, or {@code null}
     * @return the requested {@link Page} of {@link TemplateSummary}; the auto-pager re-issues this
     *         request with the same filters/sort for subsequent pages
     * @throws com.signsecure.exception.ValidationError     if the query parameters are invalid
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public Page<TemplateSummary> list(Integer page, Integer limit, TemplateStatus status,
                                      String search, String sortBy, String sortOrder) {
        QueryParams query = QueryParams.create()
                .add("page", page)
                .add("limit", limit)
                .add("status", status != null ? status.rawValue() : null)
                .add("search", search)
                .add("sortBy", sortBy)
                .add("sortOrder", sortOrder);
        PagedResponse<TemplateSummary> raw = transport.get("/templates", query,
                new TypeReference<PagedResponse<TemplateSummary>>() {});
        return new Page<>(raw.items(), raw.pageInfo(),
                nextPage -> list(nextPage, limit, status, search, sortBy, sortOrder));
    }

    /**
     * Fetches a single template ({@code GET /templates/{templateId}}).
     *
     * @param templateId the template id
     * @return the {@link Template}
     * @throws com.signsecure.exception.NotFoundError       if no template has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public Template get(String templateId) {
        return transport.get("/templates/" + enc(templateId), null, Template.class);
    }

    /**
     * Updates a template's name, description, and/or workflow ({@code PATCH /templates/{templateId}}).
     *
     * @param templateId the template id
     * @param request    the fields to update (all optional)
     * @return the updated summary fields
     * @throws com.signsecure.exception.ValidationError     if the request is invalid
     * @throws com.signsecure.exception.NotFoundError       if no template has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public UpdateTemplateResponse update(String templateId, UpdateTemplateRequest request) {
        return transport.patch("/templates/" + enc(templateId), request, UpdateTemplateResponse.class);
    }

    /**
     * Deletes a template ({@code DELETE /templates/{templateId}}). Returns no content.
     *
     * @param templateId the template id
     * @throws com.signsecure.exception.NotFoundError       if no template has that id
     * @throws com.signsecure.exception.ValidationError     if the template cannot be deleted
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public void delete(String templateId) {
        transport.delete("/templates/" + enc(templateId));
    }

    /**
     * Creates a new envelope from a template ({@code POST /templates/{templateId}/documents}),
     * mapping template recipient placeholders to concrete recipients.
     *
     * @param templateId the template id
     * @param request    the title and recipient mappings (both required)
     * @return the new envelope's id, status, and a message
     * @throws com.signsecure.exception.ValidationError     if the mapping or title is invalid
     * @throws com.signsecure.exception.NotFoundError       if no template has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public CreateEnvelopeFromTemplateResponse createEnvelope(String templateId,
                                                             CreateEnvelopeFromTemplateRequest request) {
        return transport.post("/templates/" + enc(templateId) + "/documents", request,
                CreateEnvelopeFromTemplateResponse.class);
    }

    /**
     * Duplicates a template ({@code POST /templates/{templateId}/copies}) with the server-generated
     * default name.
     *
     * @param templateId the template id
     * @return the new template's id, name, and creation timestamp
     * @throws com.signsecure.exception.NotFoundError       if no template has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public DuplicateTemplateResponse duplicate(String templateId) {
        return duplicate(templateId, null);
    }

    /**
     * Duplicates a template ({@code POST /templates/{templateId}/copies}).
     *
     * @param templateId the template id
     * @param request    an optional new name for the copy, or {@code null} for the default
     * @return the new template's id, name, and creation timestamp
     * @throws com.signsecure.exception.ValidationError     if the new name is invalid
     * @throws com.signsecure.exception.NotFoundError       if no template has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public DuplicateTemplateResponse duplicate(String templateId, DuplicateTemplateRequest request) {
        return transport.post("/templates/" + enc(templateId) + "/copies", request,
                DuplicateTemplateResponse.class);
    }

    // ----------------------------------------------------------------------------------------
    // createAndUpload convenience helper
    // ----------------------------------------------------------------------------------------

    /**
     * Creates a template and uploads its PDF in one call, mirroring
     * {@link EnvelopesResource#createAndUpload(Path, com.signsecure.model.CreateEnvelopeRequest)}.
     *
     * <p>On S3 success the original {@link CreateTemplateResponse} is returned. If the upload fails
     * the created template still exists server-side; the thrown error says so.</p>
     *
     * @param file    the PDF file to upload
     * @param request the create request; if {@code fileName} is null/blank the file's name is used
     * @return the created template
     * @throws com.signsecure.exception.ValidationError     if the create request is invalid
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if create or upload cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if create or upload exceeds the timeout
     * @throws com.signsecure.exception.SignSecureError     if the file cannot be read or S3 rejects it
     */
    public CreateTemplateResponse createAndUpload(Path file, CreateTemplateRequest request) {
        byte[] bytes = EnvelopesResource.readFile(file);
        String fileName = EnvelopesResource.resolveFileName(request.fileName(), file);
        CreateTemplateRequest effective = fileName.equals(request.fileName())
                ? request
                : new CreateTemplateRequest(request.name(), fileName, request.description(),
                        request.recipients(), request.workflow(), request.formFields());
        CreateTemplateResponse created = create(effective);
        EnvelopesResource.uploadPdf(transport, created.upload(), bytes, fileName, "template", created.id());
        return created;
    }

    /**
     * Creates a template from in-memory PDF bytes and uploads them in one call.
     *
     * @param fileBytes the PDF content
     * @param request   the create request (name and file name required)
     * @return the created template
     * @throws com.signsecure.exception.ValidationError     if the create request is invalid
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if create or upload cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if create or upload exceeds the timeout
     * @throws com.signsecure.exception.SignSecureError     if S3 rejects the upload
     */
    public CreateTemplateResponse createAndUpload(byte[] fileBytes, CreateTemplateRequest request) {
        CreateTemplateResponse created = create(request);
        EnvelopesResource.uploadPdf(transport, created.upload(), fileBytes, request.fileName(),
                "template", created.id());
        return created;
    }

    private static String enc(String pathSegment) {
        return java.net.URLEncoder.encode(pathSegment, java.nio.charset.StandardCharsets.UTF_8)
                .replace("+", "%20");
    }
}
