# Spring Coroutine Remediation Flow

1. **Inspect `@RestController` Methods**: Identify `suspend fun` handlers and `Flow<T>` return types.
2. **Provide a Managed `CoroutineDispatcher` Bean**:
   Define `@Bean fun ioDispatcher(): CoroutineDispatcher = Dispatchers.IO` in a `@Configuration` class and inject it into services.
3. **Provide an Application `CoroutineScope` Bean**:
   Create a lifecycle-managed scope with `SupervisorJob()` that cancels on `@PreDestroy`.
4. **Guard Exception Translation**: Ensure `@ControllerAdvice` and local `try/catch` blocks rethrow `CancellationException`.
