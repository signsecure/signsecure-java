package com.signsecure;

import com.signsecure.exception.ConfigurationError;
import com.signsecure.exception.RateLimitError;
import com.signsecure.exception.ServerError;
import com.signsecure.model.CreateEnvelopeFromTemplateRequest;
import com.signsecure.model.AddRecipientsRequest;
import com.signsecure.model.AddRecipientsResponse;
import com.signsecure.model.CreateEnvelopeRequest;
import com.signsecure.model.CreateEnvelopeResponse;
import com.signsecure.model.EnvelopeStatus;
import com.signsecure.model.EnvelopeSummary;
import com.signsecure.model.HealthStatus;
import com.signsecure.model.RecipientInput;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Integration tests for the resource clients, exercised against a real in-JVM HTTP server
 * (JDK {@code com.sun.net.httpserver}) so the full transport path — URL building, headers, body
 * serialization, pagination wiring, and the presigned upload — is covered end to end.
 */
class ResourceClientTest {

    /** A recorded request the stub server received. */
    record Recorded(String method, String path, String query,
                    Map<String, List<String>> headers, String body) {
    }

    private HttpServer server;
    private String baseUrl;
    private final ConcurrentLinkedQueue<Recorded> requests = new ConcurrentLinkedQueue<>();
    private final List<Handler> handlers = new ArrayList<>();

    @FunctionalInterface
    interface Handler {
        boolean handle(HttpExchange exchange, Recorded rec) throws IOException;
    }

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            Recorded rec = record(exchange);
            requests.add(rec);
            for (Handler h : handlers) {
                if (h.handle(exchange, rec)) {
                    return;
                }
            }
            respond(exchange, 404,
                    "{\"code\":\"NOT_FOUND\",\"message\":\"no stub\",\"requestId\":\"req_x\","
                            + "\"timestamp\":\"2026-07-03T00:00:00.000Z\"}");
        });
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort() + "/api/v1";
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private SignSecureClient client() {
        return SignSecureClient.builder()
                .apiKey("signsecure_test")
                .baseUrl(baseUrl)
                .timeout(Duration.ofSeconds(5))
                .maxRetries(0)
                .build();
    }

    private void stub(String method, String pathPrefix, int status, String body) {
        handlers.add((exchange, rec) -> {
            if (rec.method().equals(method) && rec.path().startsWith(pathPrefix)) {
                respond(exchange, status, body);
                return true;
            }
            return false;
        });
    }

    @Test
    void workspaceOnlyAppliesToAuthenticatedRequestsAndOnlyGetsRetry() {
        handlers.add((exchange, rec) -> {
            respond(exchange, requests.size() == 2 ? 200 : 503, "{}");
            return true;
        });
        SignSecureClient client = SignSecureClient.builder()
                .apiKey("test").baseUrl(baseUrl).maxRetries(1).workspaceId("slug:acme").build();
        client.health().check();
        assertThrows(ServerError.class, () -> client.templates().createEnvelope("tpl",
                new CreateEnvelopeFromTemplateRequest("Offer", List.of())));
        assertEquals(3, requests.size());
        for (int i = 0; i < 2; i++) {
            Recorded health = requests.remove();
            assertEquals("/api/v1/health", health.path());
            assertNull(health.headers().get(SignSecureConfig.WORKSPACE_HEADER));
        }
        Recorded post = requests.remove();
        assertEquals("POST", post.method());
        assertEquals("/api/v1/templates/tpl/documents", post.path());
        assertEquals(List.of("slug:acme"), post.headers().get(SignSecureConfig.WORKSPACE_HEADER));
    }

    @Test
    void retriesTemporaryRateLimitingButStopsOnFiniteQuotaExhaustion() {
        handlers.add((exchange, rec) -> {
            if (requests.size() == 1) {
                respond(exchange, 429, "{\"code\":\"TOO_MANY_REQUESTS\",\"message\":\"API key rate limit exceeded\"}");
            } else {
                respond(exchange, 403, "{\"code\":\"FORBIDDEN\",\"message\":\"API key usage limit exceeded\"}");
            }
            return true;
        });
        SignSecureClient client = SignSecureClient.builder().apiKey("test").baseUrl(baseUrl).build();
        RateLimitError quota = assertThrows(RateLimitError.class, () -> client.health().info());
        assertEquals(403, quota.statusCode());
        assertEquals(2, requests.size());
    }

    @Test
    void rejectsInvalidWorkspaceSelectors() {
        for (String invalid : List.of("", " ", "slug:", "a\r\nb", "a,b")) {
            assertThrows(ConfigurationError.class,
                    () -> SignSecureClient.builder().apiKey("test").workspaceId(invalid).build());
        }
    }

    @Test
    void healthCheckIsUnauthenticated() {
        stub("GET", "/api/v1/health", 200,
                "{\"status\":\"healthy\",\"timestamp\":\"2026-07-03T00:00:00.000Z\",\"version\":\"1.0\"}");
        HealthStatus h = client().health().check();
        assertEquals("healthy", h.status());
        Recorded rec = requests.peek();
        assertEquals("/api/v1/health", rec.path());
        assertNull(rec.headers().get("Authorization"), "health.check must send no Authorization header");
        assertEquals("signsecure-java/1.0.0", rec.headers().get("User-agent").get(0));
    }

    @Test
    void authenticatedCallSendsBearerAndAccept() {
        stub("GET", "/api/v1/envelopes/env_1", 200,
                "{\"id\":\"env_1\",\"title\":\"T\",\"status\":\"draft\",\"fileKey\":\"k\","
                        + "\"createdAt\":\"2026-07-03T00:00:00.000Z\",\"updatedAt\":\"2026-07-03T00:00:00.000Z\"}");
        client().envelopes().get("env_1");
        Recorded rec = requests.peek();
        assertEquals("Bearer signsecure_test", rec.headers().get("Authorization").get(0));
        assertEquals("application/json", rec.headers().get("Accept").get(0));
    }

    @Test
    void createEnvelopePostsCamelCaseBodyToCorrectPath() {
        stub("POST", "/api/v1/envelopes", 201,
                "{\"id\":\"env_9\",\"title\":\"Deal\",\"fileName\":\"c.pdf\",\"status\":\"draft\","
                        + "\"fileKey\":\"k\",\"upload\":{\"url\":\"http://s3\",\"fields\":{}},"
                        + "\"expiresIn\":3600,\"maxFileSize\":10485760,"
                        + "\"createdAt\":\"2026-07-03T00:00:00.000Z\",\"recipientsAdded\":0}");
        CreateEnvelopeResponse res = client().envelopes()
                .create(CreateEnvelopeRequest.builder("c.pdf").title("Deal").build());
        assertEquals("env_9", res.id());
        Recorded rec = requests.peek();
        assertEquals("POST", rec.method());
        assertEquals("/api/v1/envelopes", rec.path());
        assertTrue(rec.body().contains("\"fileName\":\"c.pdf\""));
        assertTrue(rec.body().contains("\"title\":\"Deal\""));
    }

    @Test
    void listEnvelopesBuildsQueryAndReturnsTypedPage() {
        stub("GET", "/api/v1/envelopes", 200,
                "{\"items\":[{\"id\":\"e1\",\"title\":\"A\",\"status\":\"pending\","
                        + "\"createdAt\":\"2026-07-03T00:00:00.000Z\",\"updatedAt\":\"2026-07-03T00:00:00.000Z\","
                        + "\"totalRecipients\":2,\"completedActions\":1}],"
                        + "\"pageInfo\":{\"page\":1,\"limit\":25,\"total\":1,\"totalPages\":1,"
                        + "\"hasNext\":false,\"hasPrevious\":false}}");
        Page<EnvelopeSummary> page = client().envelopes().list(1, 25, EnvelopeStatus.PENDING, "deal");
        assertEquals(1, page.items().size());
        assertEquals("e1", page.items().get(0).id());
        assertFalse(page.hasNext());
        Recorded rec = requests.peek();
        assertTrue(rec.query().contains("page=1"), rec.query());
        assertTrue(rec.query().contains("limit=25"), rec.query());
        assertTrue(rec.query().contains("status=pending"), rec.query());
        assertTrue(rec.query().contains("search=deal"), rec.query());
    }

    @Test
    void autoPagerFollowsHasNextAcrossPages() {
        handlers.add((exchange, rec) -> {
            if (!rec.method().equals("GET") || !rec.path().startsWith("/api/v1/envelopes")) {
                return false;
            }
            boolean pageTwo = rec.query() != null && rec.query().contains("page=2");
            String items = pageTwo
                    ? "[{\"id\":\"e2\",\"title\":\"B\",\"status\":\"pending\","
                    + "\"createdAt\":\"2026-07-03T00:00:00.000Z\",\"updatedAt\":\"2026-07-03T00:00:00.000Z\","
                    + "\"totalRecipients\":0,\"completedActions\":0}]"
                    : "[{\"id\":\"e1\",\"title\":\"A\",\"status\":\"pending\","
                    + "\"createdAt\":\"2026-07-03T00:00:00.000Z\",\"updatedAt\":\"2026-07-03T00:00:00.000Z\","
                    + "\"totalRecipients\":0,\"completedActions\":0}]";
            int pageNum = pageTwo ? 2 : 1;
            boolean hasNext = !pageTwo;
            respond(exchange, 200, "{\"items\":" + items + ",\"pageInfo\":{\"page\":" + pageNum
                    + ",\"limit\":1,\"total\":2,\"totalPages\":2,\"hasNext\":" + hasNext
                    + ",\"hasPrevious\":" + pageTwo + "}}");
            return true;
        });
        List<String> ids = client().envelopes().list(1, 1, null, null)
                .autoPagingStream().map(EnvelopeSummary::id).toList();
        assertEquals(List.of("e1", "e2"), ids);
    }

    @Test
    void addRecipientsHitsNestedPath() {
        stub("POST", "/api/v1/envelopes/env_5/recipients", 201,
                "{\"message\":\"ok\",\"recipients\":[{\"id\":\"r1\",\"name\":\"Jane\",\"email\":\"j@x.com\","
                        + "\"phone\":null,\"role\":\"signer\",\"order\":1,\"status\":\"pending\","
                        + "\"signatureMethod\":\"electronic\"}]}");
        AddRecipientsResponse res = client().recipients().add("env_5",
                new AddRecipientsRequest(List.of(RecipientInput.builder("Jane").email("j@x.com").build())));
        assertEquals("r1", res.recipients().get(0).id());
        assertEquals("/api/v1/envelopes/env_5/recipients", requests.peek().path());
    }

    @Test
    void deleteReturnsNoContent() {
        stub("DELETE", "/api/v1/envelopes/env_7", 204, "");
        client().envelopes().delete("env_7");
        Recorded rec = requests.peek();
        assertEquals("DELETE", rec.method());
        assertEquals("/api/v1/envelopes/env_7", rec.path());
    }

    @Test
    void createAndUploadRunsCreateThenPresignedPost() {
        // create returns an upload pointing back at this same server.
        String uploadUrl = baseUrl.replace("/api/v1", "") + "/s3-bucket";
        stub("POST", "/api/v1/envelopes", 201,
                "{\"id\":\"env_up\",\"title\":\"U\",\"fileName\":\"c.pdf\",\"status\":\"draft\",\"fileKey\":\"k\","
                        + "\"upload\":{\"url\":\"" + uploadUrl + "\",\"fields\":{\"key\":\"uploads/c.pdf\","
                        + "\"policy\":\"abc\"}},\"expiresIn\":3600,\"maxFileSize\":10485760,"
                        + "\"createdAt\":\"2026-07-03T00:00:00.000Z\",\"recipientsAdded\":0}");
        handlers.add((exchange, rec) -> {
            if (rec.method().equals("POST") && rec.path().equals("/s3-bucket")) {
                // Field ordering: presigned fields must precede the file part named "file".
                assertTrue(rec.body().indexOf("name=\"key\"") < rec.body().indexOf("name=\"file\""),
                        "presigned fields must come before the file part");
                assertTrue(rec.body().contains("name=\"policy\""));
                assertTrue(rec.body().contains("filename=\"c.pdf\""));
                assertNull(rec.headers().get("Authorization"), "S3 upload must not be authenticated");
                respond(exchange, 204, "");
                return true;
            }
            return false;
        });
        CreateEnvelopeResponse res = SignSecureClient.builder().apiKey("test").baseUrl(baseUrl)
                .workspaceId("personal").build().envelopes().createAndUpload("%PDF-1.7 fake".getBytes(StandardCharsets.UTF_8),
                        CreateEnvelopeRequest.builder("c.pdf").build());
        assertEquals("env_up", res.id());
        // Two requests: the create, then the S3 upload.
        assertEquals(2, requests.size());
        assertEquals(List.of("personal"), requests.remove().headers().get(SignSecureConfig.WORKSPACE_HEADER));
        assertNull(requests.remove().headers().get(SignSecureConfig.WORKSPACE_HEADER));
    }

    // ----------------------------------------------------------------------------------------

    private static Recorded record(HttpExchange exchange) throws IOException {
        String body;
        try (InputStream in = exchange.getRequestBody()) {
            body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        return new Recorded(
                exchange.getRequestMethod(),
                exchange.getRequestURI().getPath(),
                exchange.getRequestURI().getQuery(),
                exchange.getRequestHeaders(),
                body);
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        if (bytes.length == 0) {
            exchange.sendResponseHeaders(status, -1);
        } else {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
        }
        exchange.close();
    }
}
