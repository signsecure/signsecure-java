package com.signsecure.http;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.signsecure.SignSecureConfig;
import com.signsecure.exception.ApiError;
import com.signsecure.exception.AuthenticationError;
import com.signsecure.exception.ConflictError;
import com.signsecure.exception.NetworkError;
import com.signsecure.exception.NotFoundError;
import com.signsecure.exception.PermissionError;
import com.signsecure.exception.RateLimitError;
import com.signsecure.exception.ServerError;
import com.signsecure.exception.SignSecureError;
import com.signsecure.exception.TimeoutError;
import com.signsecure.exception.ValidationError;
import com.signsecure.model.ApiErrorBody;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The SDK's HTTP transport. Builds and executes requests against the SignSecure API, applying:
 * <ul>
 *   <li>authentication ({@code Authorization: Bearer <apiKey>}) on all API requests except
 *       {@code GET /health};</li>
 *   <li>standard headers ({@code User-Agent}, {@code Accept: application/json}, and
 *       {@code Content-Type: application/json} on JSON bodies);</li>
 *   <li>JSON encode/decode via a shared Jackson mapper;</li>
 *   <li>a per-attempt timeout;</li>
 *   <li>retries GET requests on 429, 5xx, network and timeout errors with exponential backoff
 *       and full jitter, honoring {@code Retry-After}, capped at {@code maxRetries};</li>
 *   <li>error-envelope parsing into the typed exception hierarchy.</li>
 * </ul>
 *
 * <p>Resource clients call the typed helpers here — {@link #get}, {@link #post},
 * {@link #patch}, {@link #delete}, and {@link #uploadToS3} — rather than touching
 * {@link java.net.http.HttpClient} directly.</p>
 */
public final class HttpTransport {

    private static final String CONTENT_TYPE = "Content-Type";
    private static final String APPLICATION_JSON = "application/json";
    private static final long BASE_BACKOFF_MILLIS = 500L;
    private static final long MAX_BACKOFF_MILLIS = 8_000L;

    private final SignSecureConfig config;
    private final ObjectMapper mapper;
    private final HttpClient httpClient;

    /**
     * Creates a transport from the given configuration. If the config supplies an
     * {@link HttpClient}, it is used; otherwise a new one is built with a connect timeout matching
     * the configured request timeout.
     *
     * @param config the client configuration
     */
    public HttpTransport(SignSecureConfig config) {
        this.config = config;
        this.mapper = Json.MAPPER;
        this.httpClient = config.httpClient() != null
                ? config.httpClient()
                : HttpClient.newBuilder()
                        .connectTimeout(config.timeout())
                        .followRedirects(HttpClient.Redirect.NEVER)
                        .build();
    }

    // ----------------------------------------------------------------------------------------
    // Typed convenience methods
    // ----------------------------------------------------------------------------------------

    /**
     * Performs an authenticated {@code GET} and deserializes the response into a simple class.
     *
     * @param path         the path relative to the base URL (e.g. {@code /envelopes})
     * @param query        the query parameters, or {@code null} for none
     * @param responseType the response type
     * @param <T>          the response type
     * @return the deserialized response, or {@code null} on 204
     */
    public <T> T get(String path, QueryParams query, Class<T> responseType) {
        return request("GET", path, query, null, javaType(responseType), true);
    }

    /**
     * Performs an authenticated {@code GET} and deserializes the response using a
     * {@link TypeReference} (for generic types such as list/map responses).
     *
     * @param path         the path relative to the base URL
     * @param query        the query parameters, or {@code null} for none
     * @param responseType the response type reference
     * @param <T>          the response type
     * @return the deserialized response, or {@code null} on 204
     */
    public <T> T get(String path, QueryParams query, TypeReference<T> responseType) {
        return request("GET", path, query, null, javaType(responseType), true);
    }

    /**
     * Performs an authenticated {@code POST} with a JSON body.
     *
     * @param path         the path relative to the base URL
     * @param body         the request body to serialize as JSON, or {@code null} for no body
     * @param responseType the response type
     * @param <T>          the response type
     * @return the deserialized response, or {@code null} on 204
     */
    public <T> T post(String path, Object body, Class<T> responseType) {
        return request("POST", path, null, body, javaType(responseType), true);
    }

    /**
     * {@link TypeReference} variant of {@link #post(String, Object, Class)}.
     *
     * @param path         the path relative to the base URL
     * @param body         the request body, or {@code null}
     * @param responseType the response type reference
     * @param <T>          the response type
     * @return the deserialized response, or {@code null} on 204
     */
    public <T> T post(String path, Object body, TypeReference<T> responseType) {
        return request("POST", path, null, body, javaType(responseType), true);
    }

    /**
     * Performs an authenticated {@code PATCH} with a JSON body.
     *
     * @param path         the path relative to the base URL
     * @param body         the request body, or {@code null}
     * @param responseType the response type
     * @param <T>          the response type
     * @return the deserialized response, or {@code null} on 204
     */
    public <T> T patch(String path, Object body, Class<T> responseType) {
        return request("PATCH", path, null, body, javaType(responseType), true);
    }

    /**
     * Performs an authenticated {@code DELETE}. Most delete endpoints return 204 (no content).
     *
     * @param path the path relative to the base URL
     */
    public void delete(String path) {
        request("DELETE", path, null, null, javaType(Void.class), true);
    }

    // ----------------------------------------------------------------------------------------
    // Core request execution with retries
    // ----------------------------------------------------------------------------------------

    /**
     * Executes a request against the SignSecure API with the full retry policy, returning the
     * deserialized body.
     *
     * @param method       the HTTP method
     * @param path         the path relative to the base URL
     * @param query        the query parameters, or {@code null}
     * @param body         the request body to serialize as JSON, or {@code null}
     * @param responseType the Jackson {@link JavaType} to deserialize the response into
     * @param authenticate whether to send the {@code Authorization} header
     * @param <T>          the response type
     * @return the deserialized response, or {@code null} on 204/empty body/Void type
     */
    public <T> T request(String method, String path, QueryParams query, Object body,
                         JavaType responseType, boolean authenticate) {
        URI uri = URI.create(config.baseUrl() + path
                + (query != null ? query.toQueryString() : ""));
        byte[] payload = encodeBody(body);

        int maxRetries = "GET".equals(method) ? config.maxRetries() : 0;
        int attempt = 0;
        SignSecureError lastError;
        while (true) {
            try {
                HttpResponse<byte[]> response = executeOnce(method, uri, payload, body != null, authenticate);
                int status = response.statusCode();
                if (status >= 200 && status < 300) {
                    return decodeBody(response.body(), responseType);
                }
                // Non-2xx: build the typed exception, then decide on retry.
                ApiError apiError = toApiError(status, response);
                if (isRetryable(apiError) && attempt < maxRetries) {
                    lastError = apiError;
                    sleepBeforeRetry(attempt, retryAfterOf(apiError));
                    attempt++;
                    continue;
                }
                throw apiError;
            } catch (SignSecureError e) {
                // Only transport-level SignSecureErrors (network/timeout) are retryable here;
                // ApiError is re-thrown above once non-retryable.
                if ((e instanceof NetworkError || e instanceof TimeoutError)
                        && attempt < maxRetries) {
                    lastError = e;
                    sleepBeforeRetry(attempt, null);
                    attempt++;
                    continue;
                }
                throw e;
            }
        }
    }

    private HttpResponse<byte[]> executeOnce(String method, URI uri, byte[] payload,
                                             boolean hasBody, boolean authenticate) {
        HttpRequest.BodyPublisher publisher = payload != null
                ? HttpRequest.BodyPublishers.ofByteArray(payload)
                : HttpRequest.BodyPublishers.noBody();

        HttpRequest.Builder rb = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(config.timeout())
                .method(method, publisher)
                .header("Accept", APPLICATION_JSON)
                .header("User-Agent", config.userAgent());

        if (hasBody) {
            rb.header(CONTENT_TYPE, APPLICATION_JSON);
        }
        // Default headers first (cannot override Authorization, applied after).
        for (Map.Entry<String, String> h : config.defaultHeaders().entrySet()) {
            if (!"Authorization".equalsIgnoreCase(h.getKey()) && !"X-API-Key".equalsIgnoreCase(h.getKey())) {
                rb.header(h.getKey(), h.getValue());
            }
        }
        if (authenticate) {
            rb.header("Authorization", "Bearer " + config.apiKey());
            if (config.workspaceId() != null) {
                rb.header(SignSecureConfig.WORKSPACE_HEADER, config.workspaceId());
            }
        }

        try {
            return httpClient.send(rb.build(), HttpResponse.BodyHandlers.ofByteArray());
        } catch (HttpTimeoutException e) {
            throw new TimeoutError("Request to " + uri + " timed out after " + config.timeout(), e);
        } catch (IOException e) {
            throw new NetworkError("Network error calling " + uri + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NetworkError("Request to " + uri + " was interrupted", e);
        }
    }

    // ----------------------------------------------------------------------------------------
    // Multipart upload to S3 (presigned POST) — no Authorization header
    // ----------------------------------------------------------------------------------------

    /**
     * Uploads a file to S3 via a presigned multipart POST. Appends every entry of {@code fields}
     * first (in iteration order), then the file part named {@code "file"} last. Sends no
     * {@code Authorization} header. Expects a {@code 204} from S3.
     *
     * <p>This does not go through the API retry loop; S3 upload retries (e.g. on an expired URL)
     * are the caller's concern via {@code generateUploadUrl}.</p>
     *
     * @param uploadUrl   the presigned S3 endpoint
     * @param fields      the presigned form fields to append before the file
     * @param fileBytes   the file content
     * @param fileName    the file name to report in the file part
     * @param contentType the file's content type (e.g. {@code application/pdf})
     * @throws SignSecureError if the upload fails or S3 returns a non-2xx status
     */
    public void uploadToS3(String uploadUrl, Map<String, String> fields, byte[] fileBytes,
                           String fileName, String contentType) {
        String boundary = "----signsecure" + Long.toHexString(System.nanoTime())
                + Long.toHexString(ThreadLocalRandom.current().nextLong());
        byte[] multipartBody = buildMultipartBody(boundary, fields, fileBytes, fileName, contentType);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uploadUrl))
                .timeout(config.timeout())
                .header(CONTENT_TYPE, "multipart/form-data; boundary=" + boundary)
                .header("User-Agent", config.userAgent())
                .POST(HttpRequest.BodyPublishers.ofByteArray(multipartBody))
                .build();

        try {
            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            int status = response.statusCode();
            if (status < 200 || status >= 300) {
                String detail = new String(response.body(), StandardCharsets.UTF_8);
                throw new SignSecureError("File upload to S3 failed with HTTP " + status
                        + (detail.isBlank() ? "" : ": " + detail));
            }
        } catch (HttpTimeoutException e) {
            throw new TimeoutError("File upload to S3 timed out after " + config.timeout(), e);
        } catch (IOException e) {
            throw new NetworkError("Network error uploading file to S3: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NetworkError("File upload to S3 was interrupted", e);
        }
    }

    private static byte[] buildMultipartBody(String boundary, Map<String, String> fields,
                                             byte[] fileBytes, String fileName, String contentType) {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        try {
            String dashBoundary = "--" + boundary + "\r\n";
            for (Map.Entry<String, String> f : fields.entrySet()) {
                out.write(dashBoundary.getBytes(StandardCharsets.UTF_8));
                out.write(("Content-Disposition: form-data; name=\"" + f.getKey() + "\"\r\n\r\n")
                        .getBytes(StandardCharsets.UTF_8));
                out.write(f.getValue().getBytes(StandardCharsets.UTF_8));
                out.write("\r\n".getBytes(StandardCharsets.UTF_8));
            }
            // The file part MUST come last, named "file".
            out.write(dashBoundary.getBytes(StandardCharsets.UTF_8));
            out.write(("Content-Disposition: form-data; name=\"file\"; filename=\"" + fileName + "\"\r\n")
                    .getBytes(StandardCharsets.UTF_8));
            out.write(("Content-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            out.write(fileBytes);
            out.write("\r\n".getBytes(StandardCharsets.UTF_8));
            out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            // ByteArrayOutputStream does not throw; defensive only.
            throw new SignSecureError("Failed to assemble multipart body", e);
        }
        return out.toByteArray();
    }

    // ----------------------------------------------------------------------------------------
    // Encoding / decoding
    // ----------------------------------------------------------------------------------------

    private byte[] encodeBody(Object body) {
        if (body == null) {
            return null;
        }
        try {
            return mapper.writeValueAsBytes(body);
        } catch (IOException e) {
            throw new SignSecureError("Failed to serialize request body", e);
        }
    }

    private <T> T decodeBody(byte[] body, JavaType type) {
        if (type.getRawClass() == Void.class || body == null || body.length == 0) {
            return null;
        }
        if (type.getRawClass() == String.class) {
            @SuppressWarnings("unchecked")
            T text = (T) new String(body, StandardCharsets.UTF_8);
            return text;
        }
        try {
            return mapper.readValue(body, type);
        } catch (IOException e) {
            throw new SignSecureError("Failed to deserialize response body: " + e.getMessage(), e);
        }
    }

    private JavaType javaType(Class<?> cls) {
        return mapper.getTypeFactory().constructType(cls);
    }

    private JavaType javaType(TypeReference<?> ref) {
        return mapper.getTypeFactory().constructType(ref);
    }

    // ----------------------------------------------------------------------------------------
    // Error mapping
    // ----------------------------------------------------------------------------------------

    private ApiError toApiError(int status, HttpResponse<byte[]> response) {
        ApiErrorBody parsed = parseErrorBody(response.body());
        String code = parsed != null ? parsed.code() : null;
        String message = parsed != null ? parsed.message() : ("HTTP " + status);
        Map<String, Object> details = parsed != null ? parsed.details() : null;
        String requestId = parsed != null ? parsed.requestId() : null;
        OffsetDateTime timestamp = parsed != null ? parsed.timestamp() : null;
        Duration retryAfter = parseRetryAfter(response);

        // 403 that indicates a usage-limit breach keeps the RateLimitError type but requires intervention.
        boolean usageLimit = status == 403 && message != null
                && message.toLowerCase(Locale.ROOT).contains("usage limit");

        if (status == 429 || usageLimit) {
            return new RateLimitError(status, code, message, details, requestId, timestamp, retryAfter);
        }
        return switch (status) {
            case 400, 422 -> new ValidationError(status, code, message, details, requestId, timestamp);
            case 401 -> new AuthenticationError(status, code, message, details, requestId, timestamp);
            case 403 -> new PermissionError(status, code, message, details, requestId, timestamp);
            case 404 -> new NotFoundError(status, code, message, details, requestId, timestamp);
            case 409 -> new ConflictError(status, code, message, details, requestId, timestamp);
            default -> {
                if (status >= 500) {
                    yield new ServerError(status, code, message, details, requestId, timestamp, retryAfter);
                }
                // Unknown 4xx -> base ApiError (non-retryable).
                yield new ApiError(status, code, message, details, requestId, timestamp);
            }
        };
    }

    private ApiErrorBody parseErrorBody(byte[] body) {
        if (body == null || body.length == 0) {
            return null;
        }
        try {
            return mapper.readValue(body, ApiErrorBody.class);
        } catch (IOException e) {
            return null; // Body was not a JSON error envelope; fall back to status-only message.
        }
    }

    private static boolean isRetryable(ApiError error) {
        return error.statusCode() == 429 || error instanceof ServerError;
    }

    private static Duration retryAfterOf(ApiError error) {
        if (error instanceof RateLimitError r) {
            return r.retryAfter();
        }
        if (error instanceof ServerError s) {
            return s.retryAfter();
        }
        return null;
    }

    private static Duration parseRetryAfter(HttpResponse<byte[]> response) {
        Optional<String> header = response.headers().firstValue("Retry-After");
        if (header.isEmpty()) {
            return null;
        }
        String value = header.get().trim();
        // delta-seconds
        try {
            long seconds = Long.parseLong(value);
            return Duration.ofSeconds(Math.max(0, seconds));
        } catch (NumberFormatException ignored) {
            // Not a number; try HTTP-date.
        }
        try {
            ZonedDateTime when = ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME);
            Duration d = Duration.between(ZonedDateTime.now(when.getZone()), when);
            return d.isNegative() ? Duration.ZERO : d;
        } catch (Exception ignored) {
            return null;
        }
    }

    // ----------------------------------------------------------------------------------------
    // Backoff
    // ----------------------------------------------------------------------------------------

    /**
     * Sleeps before the next retry. When a {@code Retry-After} duration is present it takes
     * precedence (waiting at least that long); otherwise exponential backoff with full jitter is
     * used: {@code random(0, base * 2^attempt)} capped at {@link #MAX_BACKOFF_MILLIS}.
     *
     * @param attempt    the zero-based attempt index that just failed
     * @param retryAfter the server-provided retry-after duration, or {@code null}
     */
    private void sleepBeforeRetry(int attempt, Duration retryAfter) {
        long millis;
        if (retryAfter != null) {
            millis = Math.max(retryAfter.toMillis(), computeJitterBackoff(attempt));
        } else {
            millis = computeJitterBackoff(attempt);
        }
        if (millis <= 0) {
            return;
        }
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new NetworkError("Retry backoff was interrupted", e);
        }
    }

    private static long computeJitterBackoff(int attempt) {
        long ceiling = Math.min(MAX_BACKOFF_MILLIS, BASE_BACKOFF_MILLIS * (1L << attempt));
        return ThreadLocalRandom.current().nextLong(0, ceiling + 1);
    }

    /** @return the underlying configuration (exposed for resource clients and testing). */
    public SignSecureConfig config() {
        return config;
    }

    /** @return the shared Jackson mapper. */
    public ObjectMapper mapper() {
        return mapper;
    }
}
