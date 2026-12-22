package com.signsecure.model;

/**
 * Response from the API info endpoint ({@code GET /}).
 *
 * @param name          the API name
 * @param version       the API version
 * @param endpoints     the advertised endpoint paths
 * @param documentation the documentation URL
 */
public record ApiInfo(
        String name,
        String version,
        Endpoints endpoints,
        String documentation
) {
    /**
     * Advertised endpoint paths.
     *
     * @param envelopes the envelopes endpoint path
     * @param credits   the credits endpoint path
     * @param templates the templates endpoint path
     * @param webhooks  legacy field
     * @param estamping e-stamping configuration path
     * @param workflows workflows base path
     * @param reports   reports base path
     */
    public record Endpoints(
            String envelopes,
            String credits,
            String templates,
            String webhooks,
            String estamping,
            String workflows,
            String reports
    ) {
        public Endpoints(String envelopes, String credits, String templates, String webhooks) {
            this(envelopes, credits, templates, webhooks, null, null, null);
        }
    }
}
