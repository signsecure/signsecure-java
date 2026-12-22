package com.signsecure.http;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A small ordered builder for URL query strings. Null values are skipped; enums should be passed as
 * their wire strings by the caller. Values are percent-encoded.
 *
 * <p>Resource clients use this to assemble query parameters for list and filter endpoints, then pass
 * the result to {@link HttpTransport}.</p>
 */
public final class QueryParams {

    private final Map<String, String> params = new LinkedHashMap<>();

    /** @return a new, empty {@link QueryParams}. */
    public static QueryParams create() {
        return new QueryParams();
    }

    /**
     * Adds a parameter if the value is non-null. Chainable.
     *
     * @param name  the parameter name
     * @param value the value; if {@code null}, the parameter is omitted
     * @return this instance
     */
    public QueryParams add(String name, Object value) {
        if (value != null) {
            params.put(name, String.valueOf(value));
        }
        return this;
    }

    /** @return {@code true} if no parameters have been added. */
    public boolean isEmpty() {
        return params.isEmpty();
    }

    /**
     * Renders the query string, including a leading {@code ?}, or an empty string if no parameters
     * are present.
     *
     * @return the encoded query string (e.g. {@code ?page=1&limit=50}) or {@code ""}
     */
    public String toQueryString() {
        if (params.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("?");
        boolean first = true;
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (!first) {
                sb.append('&');
            }
            first = false;
            sb.append(encode(e.getKey())).append('=').append(encode(e.getValue()));
        }
        return sb.toString();
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
