package com.signsecure;

import com.signsecure.exception.ConfigurationError;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable configuration for a {@link SignSecureClient}. Build one with {@link #builder()}.
 *
 * <p>Defaults match the SignSecure SDK contract: production base URL, a 30-second per-attempt
 * timeout, and up to 2 retries per GET request. The {@code apiKey} is required; if not set explicitly it falls back
 * to the {@code SIGNSECURE_API_KEY} environment variable, and if neither is present a
 * {@link ConfigurationError} is thrown at build time.</p>
 */
public final class SignSecureConfig {

    /** Default production base URL, including the {@code /api/v1} prefix. */
    public static final String DEFAULT_BASE_URL = "https://api.signpad.signsecure.in/api/v1";

    /** Convenience base URL for local development. */
    public static final String LOCAL_BASE_URL = "http://localhost:3000/api/v1";

    /** Default per-attempt request timeout (30 seconds). */
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

    /** Default maximum number of retries per GET request (2, i.e. up to 3 total attempts). */
    public static final int DEFAULT_MAX_RETRIES = 2;

    /** Environment variable consulted for the API key when none is passed explicitly. */
    public static final String API_KEY_ENV_VAR = "SIGNSECURE_API_KEY";

    public static final String WORKSPACE_HEADER = "X-SignSecure-Workspace-Id";

    private final String workspaceId;
    private final String apiKey;
    private final String baseUrl;
    private final Duration timeout;
    private final int maxRetries;
    private final String userAgent;
    private final Map<String, String> defaultHeaders;
    private final HttpClient httpClient;

    private SignSecureConfig(Builder b) {
        String key = b.apiKey != null ? b.apiKey : System.getenv(API_KEY_ENV_VAR);
        if (key == null || key.isBlank()) {
            throw new ConfigurationError(
                    "A SignSecure API key is required. Pass it via SignSecureConfig.builder().apiKey(...) "
                            + "or set the " + API_KEY_ENV_VAR + " environment variable.");
        }
        this.apiKey = key;

        String url = b.baseUrl != null ? b.baseUrl : DEFAULT_BASE_URL;
        // Trim a single trailing slash so path joining is predictable.
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        this.baseUrl = url;

        this.timeout = b.timeout != null ? b.timeout : DEFAULT_TIMEOUT;
        if (this.timeout.isNegative() || this.timeout.isZero()) {
            throw new ConfigurationError("timeout must be positive");
        }
        this.maxRetries = b.maxRetries != null ? b.maxRetries : DEFAULT_MAX_RETRIES;
        if (this.maxRetries < 0) {
            throw new ConfigurationError("maxRetries must be >= 0");
        }
        this.userAgent = b.userAgent != null ? b.userAgent
                : "signsecure-java/" + SignSecureClient.VERSION;
        String selector = b.workspaceId;
        Map<String, String> headers = new LinkedHashMap<>();
        for (var entry : b.defaultHeaders.entrySet()) {
            if (WORKSPACE_HEADER.equalsIgnoreCase(entry.getKey())) {
                if (selector == null) selector = entry.getValue();
            } else {
                headers.put(entry.getKey(), entry.getValue());
            }
        }
        if (selector != null && (selector.isEmpty() || selector.equals("slug:")
                || selector.chars().anyMatch(ch -> ch < '!' || ch > '~' || ch == ','))) {
            throw new ConfigurationError("Expected a workspace ID, slug:<slug>, or personal.");
        }
        this.workspaceId = selector;
        this.defaultHeaders = Collections.unmodifiableMap(headers);
        this.httpClient = b.httpClient;
    }

    /** @return the optional workspace selector for authenticated requests. */
    public String workspaceId() {
        return workspaceId;
    }

    /** @return the resolved API key (never {@code null}). */
    public String apiKey() {
        return apiKey;
    }

    /** @return the base URL with any trailing slash trimmed. */
    public String baseUrl() {
        return baseUrl;
    }

    /** @return the per-attempt request timeout. */
    public Duration timeout() {
        return timeout;
    }

    /** @return the maximum number of retries per GET request. */
    public int maxRetries() {
        return maxRetries;
    }

    /** @return the User-Agent header value. */
    public String userAgent() {
        return userAgent;
    }

    /** @return the additional default headers merged into every request (unmodifiable). */
    public Map<String, String> defaultHeaders() {
        return defaultHeaders;
    }

    /** @return a caller-provided {@link HttpClient}, or {@code null} to let the transport build one. */
    public HttpClient httpClient() {
        return httpClient;
    }

    /** @return a new configuration builder. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for {@link SignSecureConfig}.
     */
    public static final class Builder {
        private String apiKey;
        private String workspaceId;
        private String baseUrl;
        private Duration timeout;
        private Integer maxRetries;
        private String userAgent;
        private final Map<String, String> defaultHeaders = new LinkedHashMap<>();
        private HttpClient httpClient;

        private Builder() {
        }

        /**
         * Sets the API key. If unset, the {@code SIGNSECURE_API_KEY} environment variable is used.
         *
         * @param apiKey the API key (e.g. {@code signsecure_xxx})
         * @return this builder
         */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /**
         * @param workspaceId Workspace ID, {@code slug:<slug>}, or {@code personal}.
         * @return this builder
         */
        public Builder workspaceId(String workspaceId) {
            this.workspaceId = workspaceId;
            return this;
        }

        /**
         * Sets the base URL (default {@link #DEFAULT_BASE_URL}). A trailing slash is trimmed.
         *
         * @param baseUrl the base URL, including the {@code /api/v1} prefix
         * @return this builder
         */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * Sets the per-attempt request timeout (default 30s).
         *
         * @param timeout the timeout
         * @return this builder
         */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /**
         * Sets the maximum number of retries per GET request (default 2).
         *
         * @param maxRetries the retry cap ({@code >= 0})
         * @return this builder
         */
        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        /**
         * Overrides the User-Agent header (default {@code signsecure-java/<version>}).
         *
         * @param userAgent the User-Agent value
         * @return this builder
         */
        public Builder userAgent(String userAgent) {
            this.userAgent = userAgent;
            return this;
        }

        /**
         * Adds a default header merged into every request. Cannot override {@code Authorization}.
         *
         * @param name  the header name
         * @param value the header value
         * @return this builder
         */
        public Builder defaultHeader(String name, String value) {
            this.defaultHeaders.put(Objects.requireNonNull(name), Objects.requireNonNull(value));
            return this;
        }

        /**
         * Injects a custom {@link HttpClient} (for testing or custom transports).
         *
         * @param httpClient the HTTP client
         * @return this builder
         */
        public Builder httpClient(HttpClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        /**
         * Validates and builds the configuration.
         *
         * @return the immutable {@link SignSecureConfig}
         * @throws ConfigurationError if the API key is missing or a value is invalid
         */
        public SignSecureConfig build() {
            return new SignSecureConfig(this);
        }
    }
}
