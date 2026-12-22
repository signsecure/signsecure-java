# Changelog

All notable changes to the SignSecure Java SDK are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.1.0] - 2026-12-22

### Added

- Install the Sign-Pad Java SDK by SignSecure as `in.signsecure:sign-pad`.
- Update the Maven dependency and keep the existing `com.signsecure` imports.

## [1.0.1] - 2026-12-22

### Changed

- Use the Maven coordinates `in.signsecure:signsecure-java:1.0.1`. When upgrading from the GitHub release, change the dependency group from `com.signsecure` to `in.signsecure` and update the version. Java imports stay under `com.signsecure`.
- Report version 1.0.1 in the client and User-Agent.

## [1.0.0] - 2026-12-22

Initial public release.

### Added

- Select a workspace for an All resources key and check the active credit context.
- Create, publish and run reusable workflows. Inspect the run’s dispatch status before retrying.

- **Resource clients** — typed resource groups on `SignSecureClient` include
  - `health()` — `check()` (unauthenticated `GET /health`), `info()` (`GET /`);
  - `envelopes()` — `create`, `list`, `get`, `update`, `delete`, `generateUploadUrl`,
    `getDownloadUrl`, `send`, `getStatus`, `cancel`, plus the `createAndUpload` convenience helper
    (create + presigned S3 upload in one call, from a `Path` or `byte[]`);
  - `recipients()` — `add`, `list`, `remove`, `sendReminder`;
  - `formFields()` — `save`, `list`, `deleteAll`, `delete`, `getValues`;
  - `templates()` — `create`, `list`, `get`, `update`, `delete`, `createEnvelope`, `duplicate`,
    plus a `createAndUpload` helper mirroring envelopes;
  - `credits()` — `getBalance`, `listTransactions`, `getUsage`.

  List methods return the auto-paging `Page<T>` and offer both a no-arg (server defaults) and a
  filtered overload.
- **Client foundation** — `SignSecureClient` with a fluent builder, configurable via
  `SignSecureConfig` (`apiKey` with `SIGNSECURE_API_KEY` env fallback, `baseUrl` defaulting to
  the production API, per-attempt `timeout` of 30s, `maxRetries` of 2, custom `userAgent`,
  `defaultHeaders`, and an injectable `HttpClient`). Public `SignSecureClient.VERSION` constant.
- **HTTP transport** (`HttpTransport`) built on `java.net.http.HttpClient`:
  - sends `Authorization: Bearer <apiKey>` on every authenticated request (never `X-API-Key`),
    plus `User-Agent: signsecure-java/1.0.0`, `Accept: application/json`, and
    `Content-Type: application/json` on JSON bodies;
  - JSON encode/decode via a single Jackson dependency;
  - retries GET requests with exponential backoff + full jitter on HTTP 429, 5xx, network, and timeout errors,
    honoring `Retry-After`, capped at `maxRetries`;
  - presigned multipart S3 upload helper (`uploadToS3`) that appends form fields first and the
    `file` part last.
- **Typed error hierarchy** — `SignSecureError` base; `ApiError` (with `statusCode`, `code`,
  `message`, `details`, `requestId`, `timestamp`, and a `fieldErrors()` accessor) and its
  status-specific subclasses `AuthenticationError` (401), `PermissionError` (403),
  `NotFoundError` (404), `ValidationError` (400/422), `ConflictError` (409), `RateLimitError`
  (429 / 403 usage-limit, exposes `retryAfter`), `ServerError` (5xx, exposes `retryAfter`); plus
  `NetworkError`, `TimeoutError`, and `ConfigurationError`.
- **Pagination** — `Page<T>` wrapper (`items` + `pageInfo`) with an auto-paging
  `autoPagingIterator()` / `autoPagingStream()` that transparently walks all pages.
- **Fully typed models and enums** for every API schema: enums `EnvelopeStatus`,
  `RecipientRole`, `SignatureMethod`, `VerificationMethod`, `WorkflowMode`,
  `EmailNotificationPreference`, `WhatsappNotificationPreference`, `FieldType` (plus supporting
  `RecipientStatus`, `TemplateStatus`, `CreditTransactionType`, `CreditSource`, `FontFamily`,
  `FontWeight`, `FontStyle`, `RadioLayout`, `RadioDirection`, `TextPlacementPosition`), all
  forward-compatible via an `UNKNOWN` fallback; and record models `PageInfo`, `SignaturePlacement`
  (sealed union), `Position`, `RecipientInput`, `WorkflowConfig`, `CreateEnvelopeRequest`,
  `CreateEnvelopeResponse`, `Envelope`, `EnvelopeSummary`, `Recipient`, `AddRecipientsRequest`,
  `FieldValidationRules`, `RadioGroupConfig`, `RadioOption`, `FormField`, `FormFieldInput`,
  `SaveFieldsRequest`, `SendEnvelopeRequest`, `SendEnvelopeResponse`, `SigningProgress`,
  `CreateTemplateRequest`, `CreateTemplateResponse`, `Template`, `TemplateSummary`,
  `CreditTransaction`, `CreditBalance`, `CreditUsage`, `PresignedPostUpload`, `ApiErrorBody`, and
  the per-operation request/response records.

[1.1.0]: https://github.com/signsecure/signsecure-java/releases/tag/v1.1.0
[1.0.1]: https://github.com/signsecure/signsecure-java/releases/tag/v1.0.1
[1.0.0]: https://github.com/signsecure/signsecure-java/releases/tag/v1.0.0
