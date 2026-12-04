# CLI and Library Usage

## Command Syntax

```text
kotlin-server check <path> [--format json|md] [--framework ktor|spring|auto]
```

## Arguments and Flags

- `<path>`: Path to a single `.kt` source file or a directory tree containing `.kt` files.
- `--format json|md`: Selects output format. Defaults to `json`.
  - `json`: Deterministic pretty-printed JSON containing `framework`, `detectedFramework`, `summary`, and `findings`.
  - `md`: Deterministic Markdown table with rule ID, `file:line`, severity, message, and suggested fix.
- `--framework ktor|spring|auto`: Configures framework heuristics. Defaults to `auto`.
  - `ktor`: Enables Ktor routing DSL handler detection (`get("/path") { ... }`, `post("/path") { ... }`).
  - `spring`: Focuses on Spring WebFlux / coroutine controller annotations (`@GetMapping`, `@PostMapping`, etc.).
  - `auto`: Detects Ktor and Spring imports/annotations automatically.

## Exit Codes

- `0`: Scan completed with zero findings.
- `1`: Scan completed and found one or more rule violations.
- `2`: Usage error (missing command, unknown option, non-existent file, or input size limit exceeded).

## Programmatic Usage

```kotlin
import io.github.trysac.kotlin_server.Framework
import io.github.trysac.kotlin_server.KotlinCoroutineAnalyzer
import io.github.trysac.kotlin_server.KotlinServerCli
import java.nio.file.Paths

val report = KotlinCoroutineAnalyzer.scanPath(Paths.get("src/main/kotlin"), Framework.AUTO)
val cliResult = KotlinServerCli.run(arrayOf("check", "src/main/kotlin", "--format", "json"))
```
