# Server-Side Kotlin Coroutines Checklist (SK037-R01 .. SK037-R07)

- [ ] **SK037-R01 (`GlobalScope.launch/async`)**: Never use `GlobalScope`. Bind background tasks to an injected `CoroutineScope` or structured `coroutineScope { ... }`.
- [ ] **SK037-R02 (`runBlocking` in handler or `suspend`)**: Never call `runBlocking` inside `suspend` functions, Ktor route handlers, or Spring controller methods.
- [ ] **SK037-R03 (`catch (e: Exception)` / `Throwable` in `suspend`)**: Always rethrow `CancellationException` (`if (e is CancellationException) throw e`) before logging or translating errors.
- [ ] **SK037-R04 (Blocking calls in coroutines)**: Replace `Thread.sleep` with `delay()`, and wrap JDBC or blocking file I/O in `withContext(ioDispatcher)`.
- [ ] **SK037-R05 (`Flow` without `flowOn` or `catch`)**: Specify upstream context with `.flowOn(ioDispatcher)` and guard upstream errors with `.catch { ... }`.
- [ ] **SK037-R06 (Orphan `launch` without owning scope)**: Avoid `CoroutineScope(Job()).launch { ... }`. Use a lifecycle-managed scope.
- [ ] **SK037-R07 (Hardcoded `Dispatchers.IO`)**: Inject `CoroutineDispatcher` via constructor so tests can supply `StandardTestDispatcher`.
