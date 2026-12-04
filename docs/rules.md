# Rule Catalog (`SK037`)

## SK037-R01 — `GlobalScope.launch/async`

- **What**: Detects `GlobalScope.launch` and `GlobalScope.async`.
- **Why**: `GlobalScope` is not bound to any request or service lifecycle. Coroutines launched in it ignore request cancellation, leak memory, and keep running during graceful shutdown.
- **Fix**: Inject a lifecycle-managed `CoroutineScope` (for example tied to `Application` in Ktor or a Spring `@Bean` with `@PreDestroy` cancellation) or use `coroutineScope { ... }`.
- **Heuristic caveat**: Matches lexical `GlobalScope.launch` / `GlobalScope.async` outside comments and string literals.

## SK037-R02 — `runBlocking` in handler or `suspend` function

- **What**: Detects `runBlocking` inside a `suspend` function, Ktor route block, or Spring controller handler.
- **Why**: `runBlocking` parks the underlying carrier thread (Netty event loop or `Dispatchers.Default` worker), causing thread-pool starvation and deadlocks under load.
- **Fix**: Make the handler `suspend` end-to-end or use `coroutineScope` / `withContext`.
- **Heuristic caveat**: Top-level `fun main() = runBlocking { ... }` entry points outside handlers and `suspend` functions are allowed.

## SK037-R03 — Broad `catch (e: Exception)` or `Throwable` without rethrowing `CancellationException`

- **What**: Detects `catch (e: Exception)` or `catch (t: Throwable)` in `suspend` functions or coroutine blocks when `CancellationException` is not rethrown.
- **Why**: Kotlin coroutines rely on `CancellationException` for cooperative cancellation. Swallowing it prevents parent scopes and timeouts (`withTimeout`) from cancelling child work.
- **Fix**: Explicitly catch and rethrow `CancellationException` (`if (e is CancellationException) throw e`) or call `currentCoroutineContext().ensureActive()`.
- **Heuristic caveat**: Inspects the catch block and preceding catch clauses for `CancellationException`, `ensureActive()`, or direct rethrow of the caught variable.

## SK037-R04 — Blocking call in `suspend` or `Dispatchers.Default` without `withContext(IO)`

- **What**: Detects `Thread.sleep`, JDBC calls, and blocking file I/O inside `suspend` functions or `withContext(Dispatchers.Default)` without an IO dispatcher.
- **Why**: Blocking CPU-bound or event-loop threads stalls unrelated coroutines sharing the same dispatcher.
- **Fix**: Replace `Thread.sleep` with `delay()`, and wrap unavoidable blocking I/O in `withContext(ioDispatcher)`.
- **Heuristic caveat**: Recognizes `withContext(...)` blocks whose argument names an IO or blocking dispatcher.

## SK037-R05 — `Flow` without `flowOn` or `catch`

- **What**: Detects `flow { ... }`, `channelFlow { ... }`, and `callbackFlow { ... }` builders that do not chain `.flowOn(...)` or `.catch { ... }`.
- **Why**: Flows execute on the collector's context by default and propagate raw upstream exceptions directly to collectors unless encapsulated.
- **Fix**: Add `.flowOn(ioDispatcher)` and/or `.catch { ... }` to the Flow definition.
- **Heuristic caveat**: Inspects the builder block and immediate fluent operator chain.

## SK037-R06 — `launch` without an owning scope (orphan job)

- **What**: Detects ad-hoc `CoroutineScope(...).launch`, `Job().launch`, `SupervisorJob().launch`, or `Dispatchers.IO.launch`.
- **Why**: Creating an inline scope for a single `launch` detaches the job from structured concurrency and leaks it.
- **Fix**: Use `coroutineScope { launch { ... } }` or a class-level injected `CoroutineScope`.
- **Heuristic caveat**: Flags inline scope construction chained directly into `.launch` or `.async`.

## SK037-R07 — Hardcoded `Dispatchers.IO` inside function body

- **What**: Detects direct references to `Dispatchers.IO` inside function bodies.
- **Why**: Hardcoding `Dispatchers.IO` makes unit tests non-deterministic and prevents substituting `StandardTestDispatcher` in `runTest`.
- **Fix**: Inject `CoroutineDispatcher` via constructor or function parameter.
- **Heuristic caveat**: Allows `Dispatchers.IO` in constructor properties or function parameter default values.
