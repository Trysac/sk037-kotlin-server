# Ktor Coroutine Remediation Flow

1. **Inspect Route Handlers**: Locate `routing { get(...) { ... } }` and `post(...) { ... }` blocks.
2. **Remove `runBlocking`**: Ktor route lambdas are already `suspend`. Delete `runBlocking` wrappers.
3. **Application-Scoped Background Work**: Use the `Application` receiver scope or a custom child scope bound to `ApplicationStopped` monitor events instead of `GlobalScope`.
4. **Wrap Blocking JDBC**: If using synchronous JDBC (such as HikariCP + Exposed transactions), wrap the transaction inside `withContext(ioDispatcher)`.
5. **Re-run Scanner**: Confirm zero `SK037` findings.
