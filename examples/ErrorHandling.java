import com.signsecure.SignSecureClient;
import com.signsecure.exception.ApiError;
import com.signsecure.exception.AuthenticationError;
import com.signsecure.exception.NetworkError;
import com.signsecure.exception.NotFoundError;
import com.signsecure.exception.PermissionError;
import com.signsecure.exception.RateLimitError;
import com.signsecure.exception.TimeoutError;
import com.signsecure.exception.ValidationError;

import java.util.List;
import java.util.Map;

/**
 * Demonstrates the typed exception hierarchy: request a non-existent envelope and handle each
 * failure mode. Every SDK exception extends {@code SignSecureError}.
 *
 * <p>Requires {@code SIGNSECURE_API_KEY}.</p>
 */
public final class ErrorHandling {

    public static void main(String[] args) {
        SignSecureClient client = SignSecureClient.builder().build();

        try {
            client.envelopes().get("env_does_not_exist");
        } catch (NotFoundError e) {
            System.out.println("Not found. code=" + e.code() + " requestId=" + e.requestId());
        } catch (ValidationError e) {
            System.out.println("Validation failed: " + e.getMessage());
            Map<String, List<String>> fieldErrors = e.fieldErrors();
            if (fieldErrors != null) {
                fieldErrors.forEach((field, msgs) ->
                        System.out.println("  " + field + ": " + String.join(", ", msgs)));
            }
        } catch (AuthenticationError e) {
            System.out.println("Bad or missing API key.");
        } catch (PermissionError e) {
            System.out.println("Forbidden: " + e.getMessage());
        } catch (RateLimitError e) {
            if (e.statusCode() == 403) {
                System.out.println("API key quota exhausted. Check the key's usage limit.");
            } else if (e.retryAfter() != null) {
                System.out.println("Rate limited. Wait " + e.retryAfter().toSeconds() + "s.");
            } else {
                System.out.println("Rate limited. Back off before trying again.");
            }
        } catch (ApiError e) {
            // Catch-all for any other non-2xx response.
            System.out.println("API error HTTP " + e.statusCode() + " code=" + e.code());
        } catch (TimeoutError | NetworkError e) {
            System.out.println("Transport problem: " + e.getMessage());
        }
    }
}
