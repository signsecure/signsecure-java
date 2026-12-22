# SignSecure Java SDK — Examples

Runnable examples demonstrating the SDK. Each file has a `main` method.

| File | Shows |
|---|---|
| [`Quickstart.java`](Quickstart.java) | Configure a client and make a first call. |
| [`FullSigningWorkflow.java`](FullSigningWorkflow.java) | Create → upload PDF → add recipients → add fields → send → poll status. |
| [`ErrorHandling.java`](ErrorHandling.java) | Catch and inspect the typed exception hierarchy. |
| [`Pagination.java`](Pagination.java) | Walk one page and auto-page through all results. |

Set `SIGNSECURE_API_KEY` in your shell. The default API URL points to production.
For staging, set `SIGNSECURE_BASE_URL` to `https://api-stg.signpad.signsecure.in/api/v1`
and use a staging key.

From the Java SDK directory, compile all examples and try a read-only request.

```bash
mvn -q compile dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
CP="target/classes:$(cat target/classpath.txt)"
javac -cp "$CP" -d out examples/*.java
java -cp "$CP:out" Quickstart
```

In PowerShell, use `$CP = "target/classes;$(Get-Content target/classpath.txt)"`
and `java -cp "$CP;out" Quickstart` after compilation.

To send an invitation, set `SIGNER_EMAIL` to a test address you control and
put `contract.pdf` in the current directory. Run `FullSigningWorkflow` in place
of `Quickstart`. Sending can use credits.
