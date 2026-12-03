# Deterministic Coroutine Testing Flow (`runTest`)

1. Replace hardcoded `Dispatchers.IO` and `Dispatchers.Default` with constructor-injected `CoroutineDispatcher` parameters (`SK037-R07`).
2. In JUnit 5 tests, wrap coroutine assertions in `runTest { ... }`.
3. Pass `StandardTestDispatcher(testScheduler)` into the class under test.
4. Verify cancellation by launching the job, calling `advanceTimeBy(...)`, cancelling the job, and asserting that cleanup ran and `CancellationException` was not swallowed (`SK037-R03`).
