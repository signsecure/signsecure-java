# SignSecure Java SDK for SignPad

This server-side client targets [REST API v1](https://docs.signpad.signsecure.in/docs/api-reference).
The default base URL is `https://api.signpad.signsecure.in/api/v1`.
Set `SIGNSECURE_API_KEY` in the server environment. Use a key issued for the same
[environment](https://docs.signpad.signsecure.in/docs/api-reference#environments) as the API.

## Install

Use Java 17+ and Maven. Download the [JAR](https://github.com/signsecure/signsecure-java/releases/download/v1.0.1/signsecure-java-1.0.1.jar) and [POM](https://github.com/signsecure/signsecure-java/releases/download/v1.0.1/signsecure-java-1.0.1.pom) to one directory, then run the following command there to install the SDK with its dependencies.

```bash
mvn install:install-file "-Dfile=signsecure-java-1.0.1.jar" "-DpomFile=signsecure-java-1.0.1.pom"
```

Add this dependency to your application's `pom.xml`.

```xml
<dependency>
  <groupId>in.signsecure</groupId>
  <artifactId>signsecure-java</artifactId>
  <version>1.0.1</version>
</dependency>
```

When upgrading from v1.0.0, change the Maven group to `in.signsecure`. Keep your `com.signsecure` Java imports.

### Install from source

Extract the ZIP and keep the directory name shown in the install command.

[Download Java SDK](https://docs.signpad.signsecure.in/sdks/signsecure-java.zip)

Use Java 17 or later and Maven. Install the SDK in your local Maven repository.

```bash
mvn -f signsecure-java/pom.xml install
```

Use the same Maven dependency shown above.

## Check your balance

```java
import com.signsecure.SignSecureClient;

public class Balance {
    public static void main(String[] args) {
        var client = SignSecureClient.builder().build();
        var credits = client.credits().getBalance();
        System.out.println(credits.context() + " " + credits.balance());
    }
}
```

With an All resources key, add `.workspaceId("slug:acme")` before `.build()` to select a workspace.

An All resources key defaults to personal data. Omit the selector for keys
bound to a single scope. Check `context` for `personal`, `organization` or
`workspace_member` before making changes.

## Send a document

Follow the [full signing example](./examples/FullSigningWorkflow.java) with a test PDF. Set `SIGNER_EMAIL` to an address you control before running it.
Sending can use credits and notify recipients. The upload helper creates a draft,
then posts the signed form and PDF to storage. Send the draft only after the upload succeeds.

[Reusable workflows](https://docs.signpad.signsecure.in/docs/api-reference/reusable-workflows) let you publish a definition and
launch a document from it. Check the run's `dispatch` result to see whether
invitations went out. See the [SDK guide](https://docs.signpad.signsecure.in/docs/api-reference/sdks#coverage-and-retries)
for operations available through REST.

## Per-resource usage

```java
// Envelopes
client.envelopes().create(req);
client.envelopes().list();                                        // first page, defaults
client.envelopes().list(1, 50, EnvelopeStatus.PENDING, "search"); // page, limit, status, search
client.envelopes().get(envelopeId);
client.envelopes().update(envelopeId, "New title");
client.envelopes().delete(envelopeId);
client.envelopes().generateUploadUrl(envelopeId);
client.envelopes().getDownloadUrl(envelopeId);
client.envelopes().send(envelopeId);
client.envelopes().getStatus(envelopeId);
client.envelopes().cancel(envelopeId);
client.envelopes().createAndUpload(pdfPath, req);

// Recipients
client.recipients().add(envelopeId, addReq);
client.recipients().list(envelopeId);
client.recipients().remove(envelopeId, recipientId);
client.recipients().sendReminder(envelopeId, recipientId);

// Form fields
client.formFields().save(envelopeId, saveReq);
client.formFields().list(envelopeId);
client.formFields().deleteAll(envelopeId);
client.formFields().delete(envelopeId, fieldId);
client.formFields().getValues(envelopeId);

// Templates
client.templates().create(templateReq);
client.templates().list();                                            // first page, defaults
client.templates().list(1, 50, TemplateStatus.ACTIVE, null, "name", "asc");
client.templates().get(templateId);
client.templates().update(templateId, updateReq);
client.templates().delete(templateId);
client.templates().createEnvelope(templateId, fromTemplateReq);
client.templates().duplicate(templateId);
client.templates().createAndUpload(pdfPath, templateReq);

// Reusable workflows
var definitions = client.workflows().list();

// Credits
client.credits().getBalance();
client.credits().listTransactions();                          // first page, defaults
client.credits().listTransactions(1, 50, CreditTransactionType.CONSUME);
client.credits().getUsage("2026-01-01", "2026-03-31");        // YYYY-MM-DD range

// Health
client.health().check();   // unauthenticated
client.health().info();    // authenticated
```

## Error handling

Retry guidance below applies only to GET requests. A 403 usage limit requires a quota or key change.

Every non-2xx response is mapped to the most specific exception. All extend `SignSecureError`.

```java
import com.signsecure.exception.*;

try {
    client.envelopes().get("env_does_not_exist");
} catch (NotFoundError e) {
    System.out.println("Not found (requestId=" + e.requestId() + ")");
} catch (ValidationError e) {
    // Field-level detail for VALIDATION_ERROR responses:
    var fieldErrors = e.fieldErrors(); // Map<String, List<String>> or null
    System.out.println(e.code() + ": " + e.getMessage());
} catch (RateLimitError e) {
    if (e.statusCode() == 403) {
        System.out.println("API key quota exhausted. Check the key's usage limit.");
    } else if (e.retryAfter() != null) {
        System.out.println("Rate limited. Wait " + e.retryAfter().toSeconds() + "s.");
    } else {
        System.out.println("Rate limited. Back off before trying again.");
    }
} catch (AuthenticationError e) {
    System.out.println("Bad API key");
} catch (ApiError e) {
    System.out.println("HTTP " + e.statusCode() + " " + e.code());
} catch (TimeoutError | NetworkError e) {
    System.out.println("Transport problem: " + e.getMessage());
}
```

| Exception | Raised on |
|---|---|
| `AuthenticationError` | 401 |
| `PermissionError` | 403 (not a usage-limit breach) |
| `NotFoundError` | 404 |
| `ValidationError` | 400 / 422 |
| `ConflictError` | 409 |
| `RateLimitError` | 429, or 403 "usage limit exceeded" |
| `ServerError` | 5xx (retryable) |
| `NetworkError` | connection failure (retryable) |
| `TimeoutError` | per-request timeout (retryable) |

## Pagination

List endpoints return a `Page<T>` with `items()` and `pageInfo()`. To walk every page transparently,
use the auto-pager:

```java
Page<EnvelopeSummary> page = client.envelopes().list(1, 50, EnvelopeStatus.PENDING, null);

// One page:
for (EnvelopeSummary e : page.items()) { /* ... */ }

// All pages, lazily:
page.autoPagingStream().forEach(e -> System.out.println(e.title()));

// Or with an iterator:
var it = page.autoPagingIterator();
while (it.hasNext()) { System.out.println(it.next().title()); }
```

The auto-pager starts at the caller's page, advances while `pageInfo.hasNext()` is `true`, re-issues
the same request with the same filters and limit, and surfaces any page-fetch error as a thrown
exception. (Form-field list endpoints return `{ items, total }` without a `pageInfo` and are not
auto-paged.)

## Retries and timeouts

Each attempt has a 30-second timeout by default. The client retries GET requests
up to twice on transient failures such as HTTP 429, 5xx, timeouts or connection
errors. A 403 usage limit stops immediately. Writes and PDF uploads are
attempted once. If a send or launch times out, check for an existing document
before trying again. Keep the API error's `requestId` for support.

## Versioning

This SDK follows [Semantic Versioning](https://semver.org). The current version is exposed as
`SignSecureClient.VERSION` (`1.0.1`) and is sent on every request as
`User-Agent: signsecure-java/1.0.1`.

- **MAJOR** — backwards-incompatible changes to the public API.
- **MINOR** — backwards-compatible new functionality (e.g. new endpoints or models).
- **PATCH** — backwards-compatible bug fixes.

Unrecognized enum values received from the server deserialize to each enum's `UNKNOWN` constant
rather than throwing, so a newer API that adds enum values will not break an older SDK. See
[CHANGELOG.md](CHANGELOG.md) for release notes.

## License

[MIT](LICENSE) © SignSecure
