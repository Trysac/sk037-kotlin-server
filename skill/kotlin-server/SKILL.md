---
name: kotlin-server
description: "Write and review server-side Kotlin: structured concurrency, cancellation, Flow, dispatchers, Ktor and Spring coroutines. Use when editing suspend functions, scopes or Flow pipelines."
metadata:
  version: "1.0.0"
---

# kotlin-server (Lite Skill)

## When to Use

- Reviewing Kotlin backend services (Ktor or Spring) that use `suspend` functions, `CoroutineScope`, or `Flow`.
- Converting blocking Java/Kotlin service code to structured coroutines.
- Auditing code where `GlobalScope`, `runBlocking`, `Thread.sleep`, or broad `catch (e: Exception)` clauses appear.

## When NOT to use

- Kotlin Android or Compose UI code: use android-compose-review.
- Messaging reliability (outbox, idempotent consumers): use outbox-idempotency.
- Kotlin Result and exception design across a codebase: use error-handling-review.
- Spring configuration, transactions and JPA: use spring-boot3-review.
- Java-only modernization: use java21-modernize.

## Agent Flow

1. Identify the server framework (Ktor routing DSL or Spring coroutine controllers) and entry points.
2. Run the POSIX concurrency scanner script against the `.kt` files.
3. Classify findings by leak risk (`SK037-R01`, `SK037-R06`), thread starvation risk (`SK037-R02`, `SK037-R04`), cancellation breakage (`SK037-R03`), Flow safety (`SK037-R05`), and testability (`SK037-R07`).
4. Propose targeted patches: injected `CoroutineScope`, `withContext(ioDispatcher)`, and rethrowing `CancellationException`.
5. Apply patches and run the project's test suite when requested by the user.
6. Re-scan to confirm zero findings.
7. Summarize resolved issues and any remaining manual follow-ups.

## Running the Scanner Without Building the CLI

Run the POSIX shell wrapper on any `.kt` file or directory:

```sh
sh skill/kotlin-server/scripts/scan.sh path/to/src
```

- Exit `0`: No findings.
- Exit `1`: One or more findings printed as `file:line: RULE message`.
- Exit `2`: Usage error.

See `skill/kotlin-server/references/checklist.md` for the complete `SK037-R01`–`SK037-R07` checklist.
