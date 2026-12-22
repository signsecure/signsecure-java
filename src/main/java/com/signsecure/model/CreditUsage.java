package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.util.StdConverter;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

/** Credit usage statistics for a period ({@code GET /credits/usage}). */
public record CreditUsage(Double totalUsed, Period period, Breakdown breakdown) {
    /** Filters are echoed as calendar dates. Inferred bounds are timestamps or null. */
    public record Period(
            @JsonDeserialize(converter = DateBound.class) OffsetDateTime startDate,
            @JsonDeserialize(converter = DateBound.class) OffsetDateTime endDate
    ) {}

    public static final class DateBound extends StdConverter<String, OffsetDateTime> {
        @Override
        public OffsetDateTime convert(String value) {
            if (value == null) return null;
            return value.length() == 10
                    ? LocalDate.parse(value).atStartOfDay().atOffset(ZoneOffset.UTC)
                    : OffsetDateTime.parse(value);
        }
    }

    /** All returned reasons, with convenience methods for the original categories. */
    public record Breakdown(Map<String, Double> byReason) {
        @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
        public Breakdown {
            byReason = Map.copyOf(byReason);
        }

        public Breakdown(Double documentSigning, Double aadhaarEsign) {
            this(categories(documentSigning, aadhaarEsign));
        }

        private static Map<String, Double> categories(Double documentSigning, Double aadhaarEsign) {
            Map<String, Double> values = new HashMap<>();
            if (documentSigning != null) values.put("document_signing", documentSigning);
            if (aadhaarEsign != null) values.put("aadhaar_esign", aadhaarEsign);
            return values;
        }

        @JsonValue public Map<String, Double> byReason() { return byReason; }
        public Double documentSigning() { return byReason.get("document_signing"); }
        public Double aadhaarEsign() { return byReason.get("aadhaar_esign"); }
    }
}
