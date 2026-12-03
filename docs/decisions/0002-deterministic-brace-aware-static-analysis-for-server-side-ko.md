# Deterministic Brace-Aware Static Analysis for Server-Side Kotlin Coroutines

Status: accepted (generated, pending human review)

## Context

Server-side Kotlin applications built with Ktor or Spring often suffer from subtle coroutine defects: GlobalScope leaks, runBlocking inside handlers, swallowed CancellationExceptions, blocking calls on non-IO dispatchers, unguarded Flow builders, orphan jobs, and hardcoded Dispatchers.IO. The analyzer must run deterministically without network access, environment reads, or executing user code, while also offering a zero-build POSIX awk scanner for the Lite skill.

## Decision

Implement a pure Kotlin static analyzer (KotlinCoroutineAnalyzer) with comment/string stripping, brace-balanced function and block span extraction, and bounded resource limits (file size, file count, brace depth), paired with deterministic JSON and Markdown formatters and POSIX sh/awk scripts for the Lite and Pro skill packages.

## Consequences

Analysis runs deterministically in milliseconds with zero external dependencies, accurately distinguishes rethrown CancellationExceptions in SK037-R03, and provides identical rule coverage across the CLI and standalone skill scripts.
