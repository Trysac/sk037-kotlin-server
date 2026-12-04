package io.github.trysac.kotlin_server

/** Line span of a function; lines are 1-based. */
internal data class FunctionSpan(
    val startLine: Int,
    val bodyStartLine: Int,
    val endLine: Int,
    val isSuspend: Boolean,
    val isHandler: Boolean,
)

private const val HEADER_LOOKBACK_LINES = 4

/** Extracts the span of every function declared in [cleanLines]. */
internal fun extractFunctionSpans(cleanLines: List<String>): List<FunctionSpan> =
    cleanLines.indices.mapNotNull { spanAt(cleanLines, it) }

private fun spanAt(
    cleanLines: List<String>,
    index: Int,
): FunctionSpan? {
    if (!Patterns.FUN_DECL.containsMatchIn(cleanLines[index])) {
        return null
    }
    val bodyStart = findBodyStart(cleanLines, index)
    return if (bodyStart >= cleanLines.size) null else buildSpan(cleanLines, index, bodyStart)
}

private fun findBodyStart(
    cleanLines: List<String>,
    index: Int,
): Int {
    var idx = index
    while (idx < cleanLines.size && !cleanLines[idx].contains('{') && !cleanLines[idx].contains('=')) {
        idx++
    }
    return idx
}

private fun buildSpan(
    cleanLines: List<String>,
    index: Int,
    bodyStart: Int,
): FunctionSpan {
    val headerStart = maxOf(0, index - HEADER_LOOKBACK_LINES)
    val headerWindow = cleanLines.subList(headerStart, minOf(cleanLines.size, index + 2)).joinToString("\n")
    val endIndex =
        if (cleanLines[bodyStart].contains('{')) {
            findBlockEndLineIndex(cleanLines, bodyStart)
        } else {
            expressionBodyEnd(cleanLines, index, bodyStart)
        }
    return FunctionSpan(
        startLine = index + 1,
        bodyStartLine = bodyStart + 1,
        endLine = endIndex + 1,
        isSuspend = Patterns.SUSPEND_FUN.containsMatchIn(cleanLines[index]),
        isHandler = Patterns.HANDLER_LINE.containsMatchIn(headerWindow),
    )
}

/** Last line of a function whose body starts without a brace: follows lines indented deeper than the header. */
private fun expressionBodyEnd(
    cleanLines: List<String>,
    funIndex: Int,
    bodyStart: Int,
): Int {
    val funIndent = cleanLines[funIndex].takeWhile { it.isWhitespace() }.length
    var last = bodyStart
    for (j in bodyStart + 1 until cleanLines.size) {
        val line = cleanLines[j]
        if (line.isNotBlank() && !continuesDeclaration(line, funIndent)) {
            break
        }
        if (line.isNotBlank()) {
            last = j
        }
    }
    return last
}

private fun continuesDeclaration(
    line: String,
    funIndent: Int,
): Boolean = line.takeWhile { it.isWhitespace() }.length > funIndent || line.trimStart().startsWith(")")
