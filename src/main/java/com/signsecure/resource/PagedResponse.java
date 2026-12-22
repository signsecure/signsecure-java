package com.signsecure.resource;

import com.signsecure.model.PageInfo;

import java.util.List;

/**
 * Internal wire shape of a paginated list response: {@code { items: [...], pageInfo: {...} }}.
 *
 * <p>Resource clients deserialize into this record and then wrap it in a
 * {@link com.signsecure.Page} that carries the re-fetch function for auto-pagination. This type is
 * an implementation detail and is not part of the public SDK surface.</p>
 *
 * @param items    the items on this page
 * @param pageInfo the pagination metadata
 * @param <T>      the item type
 */
public record PagedResponse<T>(
        List<T> items,
        PageInfo pageInfo
) {
}
