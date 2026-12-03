# Advanced Patterns: Cancellation, Timeouts, Supervision, Flow Backpressure & `runTest`

## 1. Cooperative Cancellation & Timeouts

- Use `withTimeout(duration)` or `withTimeoutOrNull(duration)` around external calls.
- Inside CPU-heavy loops in `suspend` functions, call `ensureActive()` or `yield()` on every iteration.

## 2. Supervision (`supervisorScope` vs `coroutineScope`)

- Use `coroutineScope` when a failure in any child should cancel sibling tasks (all-or-nothing request fan-out).
- Use `supervisorScope` when child tasks are independent (batch notifications where one failure must not abort siblings).

## 3. Flow Backpressure (`buffer`, `conflate`, `collectLatest`)

- Apply `.buffer(capacity = 64)` when upstream production speed fluctuates relative to downstream persistence.
- Apply `.conflate()` for state snapshots where only the latest value matters.

## 4. Deterministic Testing with `runTest`

```kotlin
@Test
fun testServiceWithVirtualTime() = runTest {
    val testDispatcher = StandardTestDispatcher(testScheduler)
    val service = NonBlockingSuspendWorker(testDispatcher)
    // Virtual time advances deterministically without sleeping real threads.
}
```
