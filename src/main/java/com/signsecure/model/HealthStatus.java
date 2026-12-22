package com.signsecure.model;

import java.time.OffsetDateTime;

/**
 * Response from the health check ({@code GET /health}).
 *
 * @param status    the health status (e.g. {@code healthy})
 * @param timestamp the server timestamp
 * @param version   the API version
 */
public record HealthStatus(
        String status,
        OffsetDateTime timestamp,
        String version
) {
}
