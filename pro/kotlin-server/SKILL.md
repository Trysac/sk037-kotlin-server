---
name: kotlin-server
description: "Write and review server-side Kotlin: structured concurrency, cancellation, Flow, dispatchers, Ktor and Spring coroutines. Use when editing suspend functions, scopes or Flow pipelines."
---

# kotlin-server (Pro Skill)

## When to Activate

- Auditing or refactoring Ktor services or Spring Boot (`suspend` / WebFlux) controllers.
- Fixing coroutine leaks, broken request timeouts, thread-pool starvation, or flaky `runTest` suites.
- Designing `Flow`, `channelFlow`, `SupervisorJob`, or bounded concurrency pipelines.

## Complete Pro Agent Workflow

1. **Detect Framework & Entry Points**: Identify Ktor `routing` blocks or Spring `@RestController` / `@Controller` coroutine endpoints.
2. **Run Scanner**: Execute `sh pro/kotlin-server/scripts/scan-pro.sh <path>` to flag `SK037-R01` through `SK037-R07`.
3. **Triage by Failure Mode**:
   - *Thread Starvation*: `SK037-R02` (`runBlocking`), `SK037-R04` (blocking JDBC/files/sleep).
   - *Broken Cancellation & Timeouts*: `SK037-R03` (swallowed `CancellationException`).
   - *Resource & Coroutine Leaks*: `SK037-R01` (`GlobalScope`), `SK037-R06` (orphan `CoroutineScope(Job()).launch`).
   - *Pipeline & Test Hygiene*: `SK037-R05` (`Flow` context/error handling), `SK037-R07` (hardcoded `Dispatchers.IO`).
4. **Apply Framework-Specific Fixes**: Follow `flows/ktor-remediation.md`, `flows/spring-remediation.md`, and `flows/testing-with-runtest.md`.
5. **Verify with `runTest`**: Inject `StandardTestDispatcher` and verify virtual-time cancellation.
6. **Generate Audit Report**: Populate `templates/report.md` with before/after verification results.
