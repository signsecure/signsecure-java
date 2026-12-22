package com.signsecure.resource;

import com.signsecure.http.HttpTransport;
import com.signsecure.model.ApiInfo;
import com.signsecure.model.HealthStatus;

/**
 * Health and service-metadata operations.
 *
 * <p>Accessed via {@link com.signsecure.SignSecureClient#health()}.</p>
 */
public final class HealthResource {

    private final HttpTransport transport;

    /**
     * Creates the resource client.
     *
     * @param transport the shared HTTP transport
     */
    public HealthResource(HttpTransport transport) {
        this.transport = transport;
    }

    /**
     * Checks service health ({@code GET /health}). This is the only operation that is sent
     * <b>without</b> an {@code Authorization} header, even when an API key is configured.
     *
     * @return the current {@link HealthStatus}
     * @throws com.signsecure.exception.ServerError  if the service reports an error (5xx)
     * @throws com.signsecure.exception.NetworkError if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError if the request exceeds the configured timeout
     */
    public HealthStatus check() {
        return transport.request("GET", "/health", null, null,
                transport.mapper().getTypeFactory().constructType(HealthStatus.class), false);
    }

    /**
     * Fetches API metadata ({@code GET /}). Unlike {@link #check()}, this call is authenticated.
     *
     * @return the {@link ApiInfo} for the service
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public ApiInfo info() {
        return transport.get("/", null, ApiInfo.class);
    }
}
