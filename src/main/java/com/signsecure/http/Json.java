package com.signsecure.http;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Central Jackson configuration for the SDK. Exposes a single pre-configured, thread-safe
 * {@link ObjectMapper} used for all request/response (de)serialization.
 *
 * <p>Configuration highlights:</p>
 * <ul>
 *   <li>{@code java.time} support via {@link JavaTimeModule}; timestamps are written as ISO-8601
 *       strings rather than numeric arrays.</li>
 *   <li>Unknown JSON properties are ignored so new server fields never break deserialization.</li>
 * </ul>
 *
 * <p>Per-type {@code @JsonInclude(NON_NULL)} annotations on request records keep unset optional
 * fields out of request bodies.</p>
 */
public final class Json {

    /** The shared, thread-safe mapper. */
    public static final ObjectMapper MAPPER = create();

    private Json() {
    }

    private static ObjectMapper create() {
        ObjectMapper m = new ObjectMapper();
        m.registerModule(new JavaTimeModule());
        m.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        m.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return m;
    }
}
