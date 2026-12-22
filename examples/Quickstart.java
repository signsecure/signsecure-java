import com.signsecure.SignSecureClient;
import com.signsecure.SignSecureConfig;
import com.signsecure.model.ApiInfo;
import com.signsecure.model.HealthStatus;

/**
 * Quickstart: configure a client and make a first authenticated call.
 *
 * <p>Run after adding the SDK to your classpath and setting {@code SIGNSECURE_API_KEY}.</p>
 */
public final class Quickstart {

    public static void main(String[] args) {
        // The API key is read from SIGNSECURE_API_KEY if not passed explicitly.
        SignSecureClient client = SignSecureClient.builder()
                .baseUrl(System.getenv().getOrDefault("SIGNSECURE_BASE_URL",
                        SignSecureConfig.DEFAULT_BASE_URL))
                .build();

        System.out.println("SDK version: " + SignSecureClient.VERSION);
        System.out.println("User-Agent:  " + client.config().userAgent());

        // Unauthenticated health check.
        HealthStatus health = client.health().check();
        System.out.println("Health:      " + health.status() + " (API v" + health.version() + ")");

        // Authenticated API info.
        ApiInfo info = client.health().info();
        System.out.println("API:         " + info.name() + " v" + info.version());
        System.out.println("Docs:        " + info.documentation());
    }
}
