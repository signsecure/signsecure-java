package com.signsecure.resource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.signsecure.Page;
import com.signsecure.http.HttpTransport;
import com.signsecure.http.QueryParams;
import com.signsecure.model.CreditBalance;
import com.signsecure.model.CreditTransaction;
import com.signsecure.model.CreditTransactionType;
import com.signsecure.model.CreditUsage;

/**
 * Credit operations: current balance, transaction history, and usage statistics.
 *
 * <p>Accessed via {@link com.signsecure.SignSecureClient#credits()}.</p>
 */
public final class CreditsResource {

    private final HttpTransport transport;

    /**
     * Creates the resource client.
     *
     * @param transport the shared HTTP transport
     */
    public CreditsResource(HttpTransport transport) {
        this.transport = transport;
    }

    /**
     * Fetches the current credit balance ({@code GET /credits/balance}). The response shape depends
     * on the API key's context (personal vs. organization); inspect
     * {@link CreditBalance#context()} and the {@code isXxx()} helpers.
     *
     * @return the {@link CreditBalance}
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public CreditBalance getBalance() {
        return transport.get("/credits/balance", null, CreditBalance.class);
    }

    /**
     * Lists credit transactions with default paging ({@code GET /credits/transactions}).
     *
     * @return the first {@link Page} of {@link CreditTransaction}
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public Page<CreditTransaction> listTransactions() {
        return listTransactions(null, null, null);
    }

    /**
     * Lists credit transactions with filtering and paging ({@code GET /credits/transactions}).
     *
     * @param page  1-indexed page number, or {@code null} for the server default (1)
     * @param limit page size (1..100), or {@code null} for the server default (50)
     * @param type  filter by transaction type, or {@code null} for all
     * @return the requested {@link Page} of {@link CreditTransaction}; the auto-pager re-issues this
     *         request with the same filter for subsequent pages
     * @throws com.signsecure.exception.ValidationError     if the query parameters are invalid
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public Page<CreditTransaction> listTransactions(Integer page, Integer limit, CreditTransactionType type) {
        QueryParams query = QueryParams.create()
                .add("page", page)
                .add("limit", limit)
                .add("type", type != null ? type.rawValue() : null);
        PagedResponse<CreditTransaction> raw = transport.get("/credits/transactions", query,
                new TypeReference<PagedResponse<CreditTransaction>>() {});
        return new Page<>(raw.items(), raw.pageInfo(),
                nextPage -> listTransactions(nextPage, limit, type));
    }

    /**
     * Fetches usage statistics for the default (server-chosen) period
     * ({@code GET /credits/usage}).
     *
     * @return the {@link CreditUsage}
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public CreditUsage getUsage() {
        return getUsage(null, null);
    }

    /**
     * Fetches usage statistics for a date range ({@code GET /credits/usage}).
     *
     * @param startDate inclusive start date in {@code YYYY-MM-DD} format, or {@code null}
     * @param endDate   inclusive end date in {@code YYYY-MM-DD} format, or {@code null}
     * @return the {@link CreditUsage} for the period
     * @throws com.signsecure.exception.ValidationError     if the dates are malformed
     * @throws com.signsecure.exception.AuthenticationError if the API key is missing or invalid
     * @throws com.signsecure.exception.RateLimitError      if the key's usage limit is exceeded
     * @throws com.signsecure.exception.ServerError         on a 5xx server error
     * @throws com.signsecure.exception.NetworkError        if the request cannot reach the server
     * @throws com.signsecure.exception.TimeoutError        if the request exceeds the configured timeout
     */
    public CreditUsage getUsage(String startDate, String endDate) {
        QueryParams query = QueryParams.create()
                .add("startDate", startDate)
                .add("endDate", endDate);
        return transport.get("/credits/usage", query, CreditUsage.class);
    }
}
