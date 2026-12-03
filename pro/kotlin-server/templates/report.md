# Kotlin Server Coroutine Audit Report

- **Target Path**: `<path>`
- **Framework**: `<ktor|spring|auto>`
- **Status**: `<PASS|FAIL>`

## Summary of Findings

| Rule | Count | Severity | Description |
|---|---|---|---|
| `SK037-R01` | 0 | error | `GlobalScope.launch/async` |
| `SK037-R02` | 0 | error | `runBlocking` in handler or `suspend` |
| `SK037-R03` | 0 | error | Broad `catch` without rethrowing `CancellationException` |
| `SK037-R04` | 0 | error | Blocking call without IO dispatcher |
| `SK037-R05` | 0 | warning | `Flow` without `flowOn` or `catch` |
| `SK037-R06` | 0 | error | Orphan `launch` without owning scope |
| `SK037-R07` | 0 | warning | Hardcoded `Dispatchers.IO` inside function |

## Detailed Findings & Remediations

1. `file.kt:line` — Rule ID, risk explanation, and applied patch.
