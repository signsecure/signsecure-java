package com.signsecure.resource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.signsecure.Page;
import com.signsecure.http.HttpTransport;
import com.signsecure.model.AddRecipientsRequest;
import com.signsecure.model.AddRecipientsResponse;
import com.signsecure.model.Recipient;
import com.signsecure.model.SendReminderResponse;

/**
 * Recipient operations for an envelope: add, list, remove, and remind.
 *
 * <p>Accessed via {@link com.signsecure.SignSecureClient#recipients()}.</p>
 */
public final class RecipientsResource {

    private final HttpTransport transport;

    /**
     * Creates the resource client.
     *
     * @param transport the shared HTTP transport
     */
    public RecipientsResource(HttpTransport transport) {
        this.transport = transport;
    }

    /**
     * Adds recipients to an envelope ({@code POST /envelopes/{envelopeId}/recipients}). By default
     * recipients are appended; set {@code replaceExisting} on the request to replace them.
     *
     * @param envelopeId the envelope id
     * @param request    the recipients to add (at least one required)
     * @return the message and the full recipient list now on the envelope
     * @throws com.signsecure.exception.ValidationError     if a recipient is invalid or duplicated
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public AddRecipientsResponse add(String envelopeId, AddRecipientsRequest request) {
        return transport.post("/envelopes/" + enc(envelopeId) + "/recipients", request,
                AddRecipientsResponse.class);
    }

    /**
     * Lists an envelope's recipients ({@code GET /envelopes/{envelopeId}/recipients}).
     *
     * @param envelopeId the envelope id
     * @return a {@link Page} of {@link Recipient}; this endpoint does not filter, but the page still
     *         exposes {@link Page#autoPagingIterator()} for uniformity
     * @throws com.signsecure.exception.NotFoundError       if no envelope has that id
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public Page<Recipient> list(String envelopeId) {
        String path = "/envelopes/" + enc(envelopeId) + "/recipients";
        PagedResponse<Recipient> raw = transport.get(path, null,
                new TypeReference<PagedResponse<Recipient>>() {});
        return new Page<>(raw.items(), raw.pageInfo(), nextPage -> list(envelopeId));
    }

    /**
     * Removes a recipient from an envelope
     * ({@code DELETE /envelopes/{envelopeId}/recipients/{recipientId}}). Returns no content.
     *
     * @param envelopeId  the envelope id
     * @param recipientId the recipient id
     * @throws com.signsecure.exception.NotFoundError       if the envelope or recipient does not exist
     * @throws com.signsecure.exception.ValidationError     if the recipient cannot be removed in the current state
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public void remove(String envelopeId, String recipientId) {
        transport.delete("/envelopes/" + enc(envelopeId) + "/recipients/" + enc(recipientId));
    }

    /**
     * Sends a signing reminder to a recipient
     * ({@code POST /envelopes/{envelopeId}/recipients/{recipientId}/reminders}).
     *
     * @param envelopeId  the envelope id
     * @param recipientId the recipient id
     * @return the reminder result, including the running reminder count for this recipient
     * @throws com.signsecure.exception.ValidationError     if a reminder cannot be sent (e.g. already signed)
     * @throws com.signsecure.exception.NotFoundError       if the envelope or recipient does not exist
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public SendReminderResponse sendReminder(String envelopeId, String recipientId) {
        return transport.post(
                "/envelopes/" + enc(envelopeId) + "/recipients/" + enc(recipientId) + "/reminders",
                null, SendReminderResponse.class);
    }

    private static String enc(String pathSegment) {
        return java.net.URLEncoder.encode(pathSegment, java.nio.charset.StandardCharsets.UTF_8)
                .replace("+", "%20");
    }
}
