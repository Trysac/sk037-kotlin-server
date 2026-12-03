# kotlin-server

Write and review server-side Kotlin: structured concurrency, cancellation, Flow, dispatchers, Ktor and Spring coroutines. Use when editing suspend functions, scopes or Flow pipelines.

## Install

Add the library or run via the Gradle wrapper in a JDK 21 environment:

```bash
java scripts/Gradle.java test
```

Or run the zero-build POSIX awk scanner directly from `skill/kotlin-server/scripts/scan.awk`.

## Usage

Run the CLI analyzer against a Kotlin file or source directory:

```kotlin
val result = KotlinServerCli.run(arrayOf("check", "src/main/kotlin", "--format", "md", "--framework", "auto"))
println(result.stdout)
```

Example output when findings are detected (`--format md`):

```markdown
# kotlin-server Report

- **Framework mode**: `auto`
- **Detected framework**: `ktor`
- **Total findings**: 1

| Rule | Location | Severity | Message | Suggested Fix |
|---|---|---|---|---|
| `SK037-R01` | `OrderService.kt:8` | `error` | GlobalScope.launch/async breaks structured concurrency and leaks coroutines across requests. | Inject an application-bound or request-bound CoroutineScope instead of GlobalScope. |
```

## Exit codes

| Code | Meaning |
|---|---|
| `0` | Clean scan: no findings reported. |
| `1` | One or more coroutine findings reported. |
| `2` | Usage error (invalid command, flag, or missing path). |
