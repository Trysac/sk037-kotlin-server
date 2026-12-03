# Architecture

`kotlin-server` (`io.github.trysac.kotlin_server`) is a deterministic, zero-network static analyzer for server-side Kotlin coroutines targeting Ktor and Spring backends.

## Components

- `Models.kt`: Immutable domain models (`Severity`, `Framework`, `OutputFormat`, `RuleMetadata`, `Finding`, `ScanReport`).
- `RulesCatalog.kt`: Single source of truth for rules `SK037-R01` through `SK037-R07`.
- `KotlinCoroutineAnalyzer.kt`: Comment/string stripper, brace-balanced function/block span extractor, and rule evaluators with bounded input limits (`MAX_FILE_BYTES`, `MAX_FILES_SCANNED`, `MAX_BRACE_DEPTH`).
- `ReportFormatter.kt`: Deterministic JSON and Markdown serializer.
- `KotlinServerCli.kt`: Pure argument parser and command runner returning `CliResult` with exit codes `0`, `1`, or `2`.
