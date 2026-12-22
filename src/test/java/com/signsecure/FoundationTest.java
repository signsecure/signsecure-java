package com.signsecure;

import com.fasterxml.jackson.core.type.TypeReference;
import com.signsecure.exception.ConfigurationError;
import com.signsecure.http.Json;
import com.signsecure.http.QueryParams;
import com.signsecure.model.CreateEnvelopeRequest;
import com.signsecure.model.CreateEnvelopeResponse;
import com.signsecure.model.EnvelopeStatus;
import com.signsecure.model.PageInfo;
import com.signsecure.model.RecipientInput;
import com.signsecure.model.RecipientRole;
import com.signsecure.model.SignatureMethod;
import com.signsecure.model.SignaturePlacement;
import com.signsecure.model.WorkflowConfig;
import com.signsecure.model.WorkflowMode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FoundationTest {

    @Test
    void versionConstantIs100() {
        assertEquals("1.0.1", SignSecureClient.VERSION);
    }

    @Test
    void missingApiKeyThrowsConfigurationError() {
        // Assumes SIGNSECURE_API_KEY is not set in the test env.
        if (System.getenv(SignSecureConfig.API_KEY_ENV_VAR) == null) {
            assertThrows(ConfigurationError.class, () -> SignSecureConfig.builder().build());
        }
    }

    @Test
    void configDefaultsAndTrailingSlashTrim() {
        SignSecureConfig c = SignSecureConfig.builder()
                .apiKey("signsecure_test")
                .baseUrl("https://api.signpad.signsecure.in/api/v1/")
                .build();
        assertEquals("https://api.signpad.signsecure.in/api/v1", c.baseUrl());
        assertEquals(30, c.timeout().toSeconds());
        assertEquals(2, c.maxRetries());
        assertEquals("signsecure-java/1.0.1", c.userAgent());
    }

    @Test
    void requestBodySerializesCamelCaseAndOmitsNulls() throws Exception {
        CreateEnvelopeRequest req = CreateEnvelopeRequest.builder("contract.pdf")
                .title("Q3 Contract")
                .recipients(List.of(
                        RecipientInput.builder("Jane Doe")
                                .email("jane@example.com")
                                .role(RecipientRole.SIGNER)
                                .signatureMethod(SignatureMethod.ELECTRONIC)
                                .signaturePlacement(new SignaturePlacement.TextPlacement("Sign here"))
                                .build()))
                .workflow(WorkflowConfig.builder().mode(WorkflowMode.SEQUENTIAL).build())
                .build();
        String json = Json.MAPPER.writeValueAsString(req);
        assertTrue(json.contains("\"fileName\":\"contract.pdf\""));
        assertTrue(json.contains("\"signatureMethod\":\"electronic\""));
        assertTrue(json.contains("\"type\":\"text\""));
        assertTrue(json.contains("\"searchText\":\"Sign here\""));
        assertTrue(json.contains("\"mode\":\"sequential\""));
        // Unset optionals (e.g. phone, order) omitted:
        assertFalse(json.contains("\"phone\""));
        assertFalse(json.contains("\"order\""));
    }

    @Test
    void responseDeserializesWithTimestampsAndEnums() throws Exception {
        String body = "{\"id\":\"env_1\",\"title\":\"T\",\"fileName\":\"c.pdf\",\"status\":\"draft\","
                + "\"fileKey\":\"k\",\"upload\":{\"url\":\"https://s3\",\"fields\":{\"key\":\"v\"}},"
                + "\"expiresIn\":3600,\"maxFileSize\":10485760,"
                + "\"createdAt\":\"2026-03-11T10:30:00.000Z\",\"recipientsAdded\":1}";
        CreateEnvelopeResponse r = Json.MAPPER.readValue(body, CreateEnvelopeResponse.class);
        assertEquals("env_1", r.id());
        assertEquals(3600, r.expiresIn());
        assertEquals("https://s3", r.upload().url());
        assertEquals("v", r.upload().fields().get("key"));
        assertEquals(2026, r.createdAt().getYear());
    }

    @Test
    void unknownEnumMapsToUnknownNotCrash() throws Exception {
        EnvelopeStatus s = Json.MAPPER.readValue("\"some_future_status\"", EnvelopeStatus.class);
        assertEquals(EnvelopeStatus.UNKNOWN, s);
        // Known values still parse:
        assertEquals(EnvelopeStatus.COMPLETED,
                Json.MAPPER.readValue("\"completed\"", EnvelopeStatus.class));
    }

    @Test
    void signaturePlacementUnionRoundTrips() throws Exception {
        SignaturePlacement coord = new SignaturePlacement.CoordinatePlacement(
                List.of(new com.signsecure.model.Position(1, 10, 20, 200, 50)));
        String json = Json.MAPPER.writeValueAsString(coord);
        assertTrue(json.contains("\"type\":\"coordinates\""));
        SignaturePlacement back = Json.MAPPER.readValue(json, SignaturePlacement.class);
        assertInstanceOf(SignaturePlacement.CoordinatePlacement.class, back);
    }

    @Test
    void pageAutoPagerWalksAllPages() {
        // Two synthetic pages of 2 items each; page 1 fetches page 2 via its fetcher.
        PageInfo p1 = new PageInfo(1, 2, 4, 2, true, false);
        PageInfo p2 = new PageInfo(2, 2, 4, 2, false, true);
        Page<String> page2 = new Page<>(List.of("c", "d"), p2, pg -> {
            throw new IllegalStateException("page 2 has no next");
        });
        Page<String> page1 = new Page<>(List.of("a", "b"), p1, pg -> {
            assertEquals(2, pg, "auto-pager should request page 2 next");
            return page2;
        });
        List<String> all = page1.autoPagingStream().toList();
        assertEquals(List.of("a", "b", "c", "d"), all);
    }

    @Test
    void queryParamsSkipNullsAndEncode() {
        QueryParams q = QueryParams.create().add("page", 1).add("limit", 50)
                .add("search", "a b").add("status", null);
        assertEquals("?page=1&limit=50&search=a+b", q.toQueryString());
        assertTrue(QueryParams.create().isEmpty());
    }

    @Test
    void listTypeReferenceDeserializes() throws Exception {
        List<EnvelopeStatus> list = Json.MAPPER.readValue("[\"draft\",\"pending\"]",
                new TypeReference<List<EnvelopeStatus>>() {});
        assertEquals(List.of(EnvelopeStatus.DRAFT, EnvelopeStatus.PENDING), list);
    }
}
