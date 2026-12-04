package io.github.trysac.kotlin_server

/**
 * Catalog of all `SK037` coroutine analysis rules.
 */
public object RulesCatalog {
    /**
     * SK037-R01: Disallow `GlobalScope.launch` and `GlobalScope.async`.
     */
    public val R01: RuleMetadata =
        RuleMetadata(
            id = "SK037-R01",
            title = "GlobalScope launch or async",
            severity = Severity.ERROR,
            message = "GlobalScope.launch/async breaks structured concurrency and leaks coroutines across requests.",
            suggestedFix = "Inject an application-bound or request-bound CoroutineScope instead of GlobalScope.",
        )

    /**
     * SK037-R02: Disallow `runBlocking` inside handlers or `suspend` functions.
     */
    public val R02: RuleMetadata =
        RuleMetadata(
            id = "SK037-R02",
            title = "runBlocking in handler or suspend function",
            severity = Severity.ERROR,
            message =
                "runBlocking inside a suspend function or HTTP handler parks the carrier thread and risks starvation.",
            suggestedFix = "Make the surrounding pipeline suspend end-to-end or switch context with withContext.",
        )

    /**
     * SK037-R03: Broad catch swallows CancellationException.
     */
    public val R03: RuleMetadata =
        RuleMetadata(
            id = "SK037-R03",
            title = "Broad catch swallows CancellationException",
            severity = Severity.ERROR,
            message =
                "Catching Exception or Throwable in suspend code" +
                    " without rethrowing CancellationException breaks cancellation.",
            suggestedFix =
                "Rethrow CancellationException (or call currentCoroutineContext().ensureActive())" +
                    " before handling other errors.",
        )

    /**
     * SK037-R04: Blocking call in suspend without IO dispatcher.
     */
    public val R04: RuleMetadata =
        RuleMetadata(
            id = "SK037-R04",
            title = "Blocking call in suspend without IO dispatcher",
            severity = Severity.ERROR,
            message =
                "Blocking call (Thread.sleep, JDBC, or blocking file I/O)" +
                    " inside a coroutine without an IO dispatcher context.",
            suggestedFix =
                "Replace Thread.sleep with delay(), or wrap blocking JDBC/file I/O in withContext(ioDispatcher).",
        )

    /**
     * SK037-R05: `Flow` builder without upstream `flowOn` or `catch` operator.
     */
    public val R05: RuleMetadata =
        RuleMetadata(
            id = "SK037-R05",
            title = "Flow without flowOn or catch",
            severity = Severity.WARNING,
            message = "Flow pipeline is built without flowOn or catch before reaching the collector.",
            suggestedFix = "Chain .flowOn(ioDispatcher) and/or .catch { ... } on the Flow pipeline before collection.",
        )

    /**
     * SK037-R06: Unstructured `launch` creating an orphan job without an owning scope.
     */
    public val R06: RuleMetadata =
        RuleMetadata(
            id = "SK037-R06",
            title = "Orphan launch without owning scope",
            severity = Severity.ERROR,
            message = "Ad-hoc CoroutineScope(...).launch creates an unmanaged orphan job with no lifecycle owner.",
            suggestedFix = "Use coroutineScope { launch { ... } } or an injected lifecycle-managed CoroutineScope.",
        )

    /**
     * SK037-R07: Hardcoded `Dispatchers.IO` inside a function body.
     */
    public val R07: RuleMetadata =
        RuleMetadata(
            id = "SK037-R07",
            title = "Hardcoded Dispatchers.IO inside function",
            severity = Severity.WARNING,
            message = "Hardcoded Dispatchers.IO inside a function prevents deterministic testing with TestDispatcher.",
            suggestedFix =
                "Inject CoroutineDispatcher via constructor or parameter" +
                    " instead of referencing Dispatchers.IO inside the body.",
        )

    /**
     * Ordered list of all rules in the catalog.
     */
    public val ALL: List<RuleMetadata> = listOf(R01, R02, R03, R04, R05, R06, R07)

    /**
     * Looks up rule metadata by [id].
     *
     * @throws UsageException if no rule with [id] exists
     */
    public fun byId(id: String): RuleMetadata =
        ALL.firstOrNull { it.id == id }
            ?: throw UsageException("Unknown rule id: '$id'")
}
