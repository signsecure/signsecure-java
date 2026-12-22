package com.signsecure;

import com.signsecure.model.PageInfo;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * A single page of a paginated list response: the page's {@link #items()} plus its
 * {@link #pageInfo()} metadata.
 *
 * <p>Beyond holding one page, a {@code Page} can transparently walk <em>all</em> remaining pages via
 * {@link #autoPagingIterator()} / {@link #autoPagingStream()}. These start from this page and follow
 * {@link PageInfo#hasNext()}, re-issuing the underlying list request (with the same filters and
 * limit) for each subsequent page through the {@code fetcher} supplied at construction.</p>
 *
 * @param <T> the item type on this page
 */
public final class Page<T> {

    private final List<T> items;
    private final PageInfo pageInfo;
    private final IntFunction<Page<T>> fetcher;

    /**
     * Creates a page.
     *
     * @param items    the items on this page
     * @param pageInfo the pagination metadata
     * @param fetcher  a function that fetches the page at a given 1-indexed page number, using the
     *                 same filters/limit as this page; used by the auto-pager. Must not be
     *                 {@code null}.
     */
    public Page(List<T> items, PageInfo pageInfo, IntFunction<Page<T>> fetcher) {
        this.items = items;
        this.pageInfo = pageInfo;
        this.fetcher = Objects.requireNonNull(fetcher, "fetcher");
    }

    /** @return the items on this page. */
    public List<T> items() {
        return items;
    }

    /** @return the pagination metadata for this page. */
    public PageInfo pageInfo() {
        return pageInfo;
    }

    /** @return {@code true} if a next page exists. */
    public boolean hasNext() {
        return pageInfo != null && pageInfo.hasNext();
    }

    /**
     * Fetches the next page.
     *
     * @return the next {@link Page}
     * @throws NoSuchElementException if there is no next page (see {@link #hasNext()})
     */
    public Page<T> nextPage() {
        if (!hasNext()) {
            throw new NoSuchElementException("No next page");
        }
        return fetcher.apply(pageInfo.page() + 1);
    }

    /**
     * Returns an iterator that transparently yields every item across this and all following pages,
     * starting from this page and advancing while {@link PageInfo#hasNext()} is {@code true}. Errors
     * from any page fetch propagate as thrown exceptions.
     *
     * @return an auto-paging {@link Iterator} over all items
     */
    public Iterator<T> autoPagingIterator() {
        return new Iterator<>() {
            private Page<T> current = Page.this;
            private Iterator<T> pageItems = Page.this.items.iterator();

            @Override
            public boolean hasNext() {
                while (!pageItems.hasNext() && current.hasNext()) {
                    current = current.nextPage();
                    pageItems = current.items.iterator();
                }
                return pageItems.hasNext();
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return pageItems.next();
            }
        };
    }

    /**
     * Returns a sequential {@link Stream} over every item across this and all following pages. The
     * stream is lazy: subsequent pages are fetched only as the stream is consumed.
     *
     * @return an auto-paging {@link Stream} over all items
     */
    public Stream<T> autoPagingStream() {
        Spliterator<T> spliterator = Spliterators.spliteratorUnknownSize(
                autoPagingIterator(), Spliterator.ORDERED | Spliterator.NONNULL);
        return StreamSupport.stream(spliterator, false);
    }
}
