package io.github.trysac.kotlin_server

private const val CATCH_LOOKBACK_LINES = 8

/** Index of the line closing the first block opened at or after [startLineIndex]. */
internal fun findBlockEndLineIndex(
    cleanLines: List<String>,
    startLineIndex: Int,
): Int {
    val counter = BraceCounter()
    val end = (startLineIndex until cleanLines.size).firstOrNull { counter.feed(cleanLines[it]) }
    return end ?: (cleanLines.size - 1)
}

/** True when [targetIndex] sits inside a block whose header line matches [headerRegex]. */
internal fun isInsideBlockMatching(
    cleanLines: List<String>,
    targetIndex: Int,
    headerRegex: Regex,
): Boolean =
    (0..targetIndex).any { i ->
        headerRegex.containsMatchIn(cleanLines[i]) && targetIndex in i..findBlockEndLineIndex(cleanLines, i)
    }

/** True when [targetIndex] sits inside a Ktor or Spring handler block (never for Spring-only mode). */
internal fun isInsideKtorRouteBlock(
    cleanLines: List<String>,
    targetIndex: Int,
    framework: Framework,
): Boolean = framework != Framework.SPRING && isInsideBlockMatching(cleanLines, targetIndex, Patterns.HANDLER_LINE)

/** True when [targetIndex] sits inside a coroutine builder block. */
internal fun isInsideCoroutineBlock(
    cleanLines: List<String>,
    targetIndex: Int,
): Boolean = isInsideBlockMatching(cleanLines, targetIndex, Patterns.COROUTINE_BUILDER)

/** True when a `CancellationException` appears shortly before the catch at [catchLineIndex]. */
internal fun hasPrecedingCancellationCatch(
    cleanLines: List<String>,
    catchLineIndex: Int,
): Boolean =
    (maxOf(0, catchLineIndex - CATCH_LOOKBACK_LINES) until catchLineIndex)
        .any { cleanLines[it].contains("CancellationException") }

/** True when [line] is a function header whose `Dispatchers.IO` is a parameter default. */
internal fun isParameterDefaultOnHeaderLine(line: String): Boolean {
    val funIdx = line.indexOf("fun ")
    val ioIdx = line.indexOf("Dispatchers.IO")
    val braceIdx = line.indexOf('{')
    return funIdx >= 0 && ioIdx > funIdx && (braceIdx < 0 || ioIdx < braceIdx)
}
