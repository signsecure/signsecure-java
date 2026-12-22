package com.signsecure.resource;

import com.signsecure.http.HttpTransport;
import com.signsecure.model.GetFilledValuesResponse;
import com.signsecure.model.ListFormFieldsResponse;
import com.signsecure.model.SaveFieldsRequest;
import com.signsecure.model.SaveFieldsResponse;

/**
 * Form-field operations for an envelope: save the field layout, list it, delete fields, and read the
 * values recipients have filled in.
 *
 * <p>Accessed via {@link com.signsecure.SignSecureClient#formFields()}.</p>
 *
 * <p>Unlike the other list endpoints, {@link #list} and {@link #getValues} return a flat
 * {@code total} count (no {@code pageInfo}) and are not auto-paged.</p>
 */
public final class FormFieldsResource {

    private final HttpTransport transport;

    /**
     * Creates the resource client.
     *
     * @param transport the shared HTTP transport
     */
    public FormFieldsResource(HttpTransport transport) {
        this.transport = transport;
    }

    /**
     * Saves the form fields on an envelope ({@code POST /envelopes/{envelopeId}/fields}). By default
     * this <b>replaces</b> the existing field set ({@code replaceExisting} defaults to {@code true}).
     *
     * @param envelopeId the envelope id
     * @param request    the fields to save (at least one required)
     * @return the message, the saved fields, and the total count
     * @throws com.signsecure.exception.ValidationError     if a field is invalid (e.g. bad coordinates)
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public SaveFieldsResponse save(String envelopeId, SaveFieldsRequest request) {
        return transport.post("/envelopes/" + enc(envelopeId) + "/fields", request,
                SaveFieldsResponse.class);
    }

    /**
     * Lists an envelope's form fields ({@code GET /envelopes/{envelopeId}/fields}).
     *
     * @param envelopeId the envelope id
     * @return the fields and their total count (no pagination)
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public ListFormFieldsResponse list(String envelopeId) {
        return transport.get("/envelopes/" + enc(envelopeId) + "/fields", null,
                ListFormFieldsResponse.class);
    }

    /**
     * Deletes all form fields on an envelope ({@code DELETE /envelopes/{envelopeId}/fields}). Returns
     * no content.
     *
     * @param envelopeId the envelope id
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.ValidationError     if the fields cannot be deleted in the current state
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public void deleteAll(String envelopeId) {
        transport.delete("/envelopes/" + enc(envelopeId) + "/fields");
    }

    /**
     * Deletes a single form field ({@code DELETE /envelopes/{envelopeId}/fields/{fieldId}}). Returns
     * no content.
     *
     * @param envelopeId the envelope id
     * @param fieldId    the field id
     * @throws com.signsecure.exception.NotFoundError       if the envelope or field does not exist
     * @throws com.signsecure.exception.ValidationError     if the field cannot be deleted in the current state
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public void delete(String envelopeId, String fieldId) {
        transport.delete("/envelopes/" + enc(envelopeId) + "/fields/" + enc(fieldId));
    }

    /**
     * Reads the values recipients have filled into the form fields
     * ({@code GET /envelopes/{envelopeId}/fields/values}). Each value's {@code value} is untyped JSON
     * (string, number, or boolean depending on the field type).
     *
     * @param envelopeId the envelope id
     * @return the filled values and their total count (no pagination)
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public GetFilledValuesResponse getValues(String envelopeId) {
        return transport.get("/envelopes/" + enc(envelopeId) + "/fields/values", null,
                GetFilledValuesResponse.class);
    }

    private static String enc(String pathSegment) {
        return java.net.URLEncoder.encode(pathSegment, java.nio.charset.StandardCharsets.UTF_8)
                .replace("+", "%20");
    }
}
