package com.signsecure;

import com.signsecure.http.HttpTransport;
import com.signsecure.resource.CreditsResource;
import com.signsecure.resource.EnvelopesResource;
import com.signsecure.resource.FormFieldsResource;
import com.signsecure.resource.HealthResource;
import com.signsecure.resource.RecipientsResource;
import com.signsecure.resource.TemplatesResource;
import com.signsecure.resource.WorkflowsResource;

/**
 * The entry point to the SignSecure Java SDK. Construct one with your API key, then access the
 * resource groups hanging off it.
 *
 * <p><b>Quick start:</b></p>
 * <pre>{@code
 * SignSecureClient client = SignSecureClient.builder()
 *         .apiKey("signsecure_xxx")   // or set SIGNSECURE_API_KEY
 *         .build();
 *
 * CreateEnvelopeResponse env = client.envelopes().createAndUpload(
 *         Path.of("contract.pdf"),
 *         CreateEnvelopeRequest.builder("contract.pdf").title("Q3 Contract").build());
 * }</pre>
 *
 * <p>The client provides these resource groups: {@link #health()}, {@link #envelopes()},
 * {@link #recipients()}, {@link #formFields()}, {@link #templates()}, {@link #credits()}, and {@link #workflows()}.</p>
 *
 * <p>Configuration (base URL, timeout, retries, custom headers, injected HTTP client) is provided
 * via {@link SignSecureConfig}. The client is immutable and thread-safe; create one and share it.</p>
 */
public final class SignSecureClient {

    /** The SDK semantic version. Sent as part of the {@code User-Agent} header. */
    public static final String VERSION = "1.1.0";

    private final SignSecureConfig config;
    private final HttpTransport transport;

    private final HealthResource health;
    private final EnvelopesResource envelopes;
    private final RecipientsResource recipients;
    private final FormFieldsResource formFields;
    private final TemplatesResource templates;
    private final CreditsResource credits;
    private final WorkflowsResource workflows;

    /**
     * Creates a client from an explicit configuration.
     *
     * @param config the configuration (see {@link SignSecureConfig#builder()})
     */
    public SignSecureClient(SignSecureConfig config) {
        this.config = config;
        this.transport = new HttpTransport(config);
        this.health = new HealthResource(transport);
        this.envelopes = new EnvelopesResource(transport);
        this.recipients = new RecipientsResource(transport);
        this.formFields = new FormFieldsResource(transport);
        this.templates = new TemplatesResource(transport);
        this.credits = new CreditsResource(transport);
        this.workflows = new WorkflowsResource(transport);
    }

    /**
     * Convenience factory using only an API key and otherwise-default configuration.
     *
     * @param apiKey the API key (e.g. {@code signsecure_xxx})
     * @return a configured client
     */
    public static SignSecureClient withApiKey(String apiKey) {
        return new SignSecureClient(SignSecureConfig.builder().apiKey(apiKey).build());
    }

    /**
     * Starts building a client. Delegates to {@link SignSecureConfig.Builder}; call
     * {@link Builder#build()} to obtain the client.
     *
     * @return a new client builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /** @return the immutable configuration this client was built with. */
    public SignSecureConfig config() {
        return config;
    }

    /** @return the shared HTTP transport used by all resource clients. */
    public HttpTransport transport() {
        return transport;
    }

    /** @return the health / service-metadata resource ({@code /health}, {@code /}). */
    public HealthResource health() {
        return health;
    }

    /** @return the envelopes resource ({@code /envelopes} ...). */
    public EnvelopesResource envelopes() {
        return envelopes;
    }

    /** @return the recipients resource ({@code /envelopes/{id}/recipients} ...). */
    public RecipientsResource recipients() {
        return recipients;
    }

    /** @return the form-fields resource ({@code /envelopes/{id}/fields} ...). */
    public FormFieldsResource formFields() {
        return formFields;
    }

    /** @return the templates resource ({@code /templates} ...). */
    public TemplatesResource templates() {
        return templates;
    }

    /** @return the credits resource ({@code /credits} ...). */
    public CreditsResource credits() {
        return credits;
    }

    /** @return reusable workflow definition and launch operations. */
    public WorkflowsResource workflows() { return workflows; }


    /**
     * Fluent builder that mirrors {@link SignSecureConfig.Builder} and produces a
     * {@link SignSecureClient}.
     */
    public static final class Builder {
        private final SignSecureConfig.Builder configBuilder = SignSecureConfig.builder();

        private Builder() {
        }

        /** @param apiKey the API key @return this builder */
        public Builder apiKey(String apiKey) { configBuilder.apiKey(apiKey); return this; }
        /** @param workspaceId workspace ID, {@code slug:<slug>}, or {@code personal} @return this builder */
        public Builder workspaceId(String workspaceId) { configBuilder.workspaceId(workspaceId); return this; }
        /** @param baseUrl the base URL @return this builder */
        public Builder baseUrl(String baseUrl) { configBuilder.baseUrl(baseUrl); return this; }
        /** @param timeout the per-attempt timeout @return this builder */
        public Builder timeout(java.time.Duration timeout) { configBuilder.timeout(timeout); return this; }
        /** @param maxRetries the retry cap @return this builder */
        public Builder maxRetries(int maxRetries) { configBuilder.maxRetries(maxRetries); return this; }
        /** @param userAgent the User-Agent value @return this builder */
        public Builder userAgent(String userAgent) { configBuilder.userAgent(userAgent); return this; }
        /** @param name header name @param value header value @return this builder */
        public Builder defaultHeader(String name, String value) { configBuilder.defaultHeader(name, value); return this; }
        /** @param httpClient a custom HTTP client @return this builder */
        public Builder httpClient(java.net.http.HttpClient httpClient) { configBuilder.httpClient(httpClient); return this; }

        /**
         * Builds the client.
         *
         * @return a configured {@link SignSecureClient}
         * @throws com.signsecure.exception.ConfigurationError if the API key is missing or invalid
         */
        public SignSecureClient build() {
            return new SignSecureClient(configBuilder.build());
        }
    }
}
