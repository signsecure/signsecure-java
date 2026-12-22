package com.signsecure.model;

/**
 * Pagination metadata returned by paginated list endpoints.
 *
 * @param page        the current page number (1-indexed)
 * @param limit       the page size used for this response
 * @param total       the total number of items across all pages
 * @param totalPages  the total number of pages
 * @param hasNext     {@code true} if a next page exists
 * @param hasPrevious {@code true} if a previous page exists
 */
public record PageInfo(
        int page,
        int limit,
        int total,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious
) {
}
