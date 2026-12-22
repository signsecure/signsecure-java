import com.signsecure.Page;
import com.signsecure.SignSecureClient;
import com.signsecure.model.EnvelopeStatus;
import com.signsecure.model.EnvelopeSummary;

/**
 * Demonstrates pagination: fetch a single page, then transparently auto-page through all results.
 *
 * <p>{@code client.envelopes().list(...)} returns a {@link Page}. The page holds one page of items
 * plus its {@code pageInfo}, and its auto-pager re-issues the request with the same filters for each
 * subsequent page.</p>
 *
 * <p>Requires {@code SIGNSECURE_API_KEY}.</p>
 */
public final class Pagination {

    public static void main(String[] args) {
        SignSecureClient client = SignSecureClient.builder().build();

        // First page: pending envelopes, 25 per page.
        Page<EnvelopeSummary> firstPage =
                client.envelopes().list(1, 25, EnvelopeStatus.PENDING, null);
        System.out.println("Page 1 has " + firstPage.items().size() + " of "
                + firstPage.pageInfo().total() + " total");

        // Auto-page through everything, lazily (subsequent pages are fetched on demand).
        long count = firstPage.autoPagingStream()
                .peek(e -> System.out.println("  " + e.id() + " — " + e.title()))
                .count();
        System.out.println("Walked " + count + " envelopes across all pages");

        // The iterator form works too:
        // Iterator<EnvelopeSummary> it = client.envelopes().list().autoPagingIterator();
        // while (it.hasNext()) { EnvelopeSummary e = it.next(); ... }
    }
}
