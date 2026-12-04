package io.github.trysac.kotlin_server

import java.nio.charset.StandardCharsets
import java.nio.file.Path

/**
 * Deterministic static analyzer for server-side Kotlin coroutines.
 */
public object KotlinCoroutineAnalyzer {
    /** Maximum size in bytes of a single `.kt` source file (1 MiB). */
    public const val MAX_FILE_BYTES: Int = 1_048_576

    /** Maximum number of `.kt` files scanned in a single invocation. */
    public const val MAX_FILES_SCANNED: Int = 5_000

    /** Maximum brace nesting depth tolerated during scanning. */
    public const val MAX_BRACE_DEPTH: Int = 256

    private const val TAIL_WINDOW_LINES: Int = 3

    /**
     * Scans [target] (a `.kt` file or directory containing `.kt` files) and returns a deterministic [ScanReport].
     *
     * @param target Path to a Kotlin file or root directory.
     * @param framework Framework selection (`ktor`, `spring`, or `auto`).
     * @throws UsageException if [target] does not exist or cannot be read
     * @throws InputLimitExceededException if any file or total file count exceeds limits
     */
    public fun scanPath(
        target: Path,
        framework: Framework = Framework.AUTO,
    ): ScanReport {
        val sources = SourceScanner.load(target)
        val resolvedFramework = SourceScanner.resolveFramework(framework, sources.map { it.second })
        val allFindings = sources.flatMap { (displayPath, content) -> analyzeSource(content, displayPath, framework) }
        return ScanReport(
            framework = framework,
            detectedFramework = resolvedFramework,
            findings = allFindings.sorted(),
        )
    }

    /**
     * Analyzes an in-memory Kotlin [source] string and returns sorted [Finding]s.
     *
     * @param source Kotlin source code.
     * @param filePath Display path recorded on each finding.
     * @param framework Framework mode.
     * @throws BlankInputException if [filePath] is blank
     * @throws InputLimitExceededException if [source] exceeds [MAX_FILE_BYTES] or brace depth exceeds [MAX_BRACE_DEPTH]
     */
    public fun analyzeSource(
        source: String,
        filePath: String = "Source.kt",
        framework: Framework = Framework.AUTO,
    ): List<Finding> {
        if (filePath.isBlank()) {
            throw BlankInputException("filePath is blank")
        }
        val byteCount = source.toByteArray(StandardCharsets.UTF_8).size
        if (byteCount > MAX_FILE_BYTES) {
            throw InputLimitExceededException("Source exceeds maximum size of $MAX_FILE_BYTES bytes")
        }

        val normalizedPath = filePath.replace('\\', '/')
        val rawLines = source.split("\n").map { it.trimEnd('\r') }
        val cleanLines = LineCleaner().clean(rawLines)

        val findings = mutableListOf<Finding>()
        val functionSpans = extractFunctionSpans(cleanLines)

        checkR01(cleanLines, normalizedPath, findings)
        checkR02(cleanLines, functionSpans, normalizedPath, framework, findings)
        checkR03(cleanLines, functionSpans, normalizedPath, findings)
        checkR04(cleanLines, functionSpans, normalizedPath, findings)
        checkR05(cleanLines, normalizedPath, findings)
        checkR06(cleanLines, normalizedPath, findings)
        checkR07(cleanLines, functionSpans, normalizedPath, findings)

        return findings.sorted()
    }

    private fun checkR01(
        cleanLines: List<String>,
        filePath: String,
        findings: MutableList<Finding>,
    ) {
        for ((index, line) in cleanLines.withIndex()) {
            if (Patterns.GLOBAL_SCOPE.containsMatchIn(line)) {
                findings.add(RulesCatalog.R01.toFinding(filePath, index + 1))
            }
        }
    }

    private fun checkR02(
        cleanLines: List<String>,
        functionSpans: List<FunctionSpan>,
        filePath: String,
        framework: Framework,
        findings: MutableList<Finding>,
    ) {
        for ((index, line) in cleanLines.withIndex()) {
            if (!Patterns.RUN_BLOCKING.containsMatchIn(line)) {
                continue
            }
            val lineNum = index + 1
            val enclosing = functionSpans.filter { lineNum in it.startLine..it.endLine }
            val inSuspendOrHandler =
                enclosing.any { it.isSuspend || it.isHandler } ||
                    isInsideKtorRouteBlock(cleanLines, index, framework)
            if (inSuspendOrHandler) {
                findings.add(RulesCatalog.R02.toFinding(filePath, lineNum))
            }
        }
    }

    private fun checkR03(
        cleanLines: List<String>,
        functionSpans: List<FunctionSpan>,
        filePath: String,
        findings: MutableList<Finding>,
    ) {
        for ((index, line) in cleanLines.withIndex()) {
            val match = Patterns.CATCH_BROAD.find(line)
            if (match != null && swallowsCancellation(cleanLines, functionSpans, index, match.groupValues[1])) {
                findings.add(RulesCatalog.R03.toFinding(filePath, index + 1))
            }
        }
    }

    private fun swallowsCancellation(
        cleanLines: List<String>,
        functionSpans: List<FunctionSpan>,
        index: Int,
        exceptionVar: String,
    ): Boolean {
        val lineNum = index + 1
        val inSuspendContext =
            functionSpans.any { it.isSuspend && lineNum in it.startLine..it.endLine } ||
                isInsideCoroutineBlock(cleanLines, index)
        if (!inSuspendContext || hasPrecedingCancellationCatch(cleanLines, index)) {
            return false
        }
        val catchEndIndex = findBlockEndLineIndex(cleanLines, index)
        val catchBody = cleanLines.subList(index, catchEndIndex + 1).joinToString("\n")
        val rethrowVar = Regex("""\bthrow\s+${Regex.escape(exceptionVar)}\b""")
        return !Patterns.RETHROW_CANCELLATION.containsMatchIn(catchBody) && !rethrowVar.containsMatchIn(catchBody)
    }

    private fun checkR04(
        cleanLines: List<String>,
        functionSpans: List<FunctionSpan>,
        filePath: String,
        findings: MutableList<Finding>,
    ) {
        for ((index, line) in cleanLines.withIndex()) {
            if (!Patterns.BLOCKING_CALL.containsMatchIn(line)) {
                continue
            }
            val lineNum = index + 1
            val inSuspend =
                functionSpans.any { it.isSuspend && lineNum in it.startLine..it.endLine } ||
                    isInsideCoroutineBlock(cleanLines, index)
            val inDefaultDispatcher = isInsideBlockMatching(cleanLines, index, Patterns.WITH_CONTEXT_DEFAULT)
            val inIoDispatcher = isInsideBlockMatching(cleanLines, index, Patterns.WITH_CONTEXT_IO)
            val isThreadSleep = line.contains("Thread.sleep(")
            val blockingInSuspend = inSuspend && (isThreadSleep || !inIoDispatcher)
            if (inDefaultDispatcher || blockingInSuspend) {
                findings.add(RulesCatalog.R04.toFinding(filePath, lineNum))
            }
        }
    }

    private fun checkR05(
        cleanLines: List<String>,
        filePath: String,
        findings: MutableList<Finding>,
    ) {
        for ((index, line) in cleanLines.withIndex()) {
            if (!Patterns.FLOW_BUILDER.containsMatchIn(line)) {
                continue
            }
            val blockEnd = findBlockEndLineIndex(cleanLines, index)
            val tailEnd = minOf(cleanLines.size - 1, blockEnd + TAIL_WINDOW_LINES)
            val window = cleanLines.subList(index, tailEnd + 1).joinToString("\n")
            if (!Patterns.FLOW_OPERATOR.containsMatchIn(window)) {
                findings.add(RulesCatalog.R05.toFinding(filePath, index + 1))
            }
        }
    }

    private fun checkR06(
        cleanLines: List<String>,
        filePath: String,
        findings: MutableList<Finding>,
    ) {
        for ((index, line) in cleanLines.withIndex()) {
            if (Patterns.ORPHAN_LAUNCH.containsMatchIn(line)) {
                findings.add(RulesCatalog.R06.toFinding(filePath, index + 1))
            }
        }
    }

    private fun checkR07(
        cleanLines: List<String>,
        functionSpans: List<FunctionSpan>,
        filePath: String,
        findings: MutableList<Finding>,
    ) {
        for ((index, line) in cleanLines.withIndex()) {
            if (!Patterns.HARDCODED_IO.containsMatchIn(line)) {
                continue
            }
            val lineNum = index + 1
            val insideBody =
                functionSpans.any { span ->
                    lineNum in span.bodyStartLine..span.endLine &&
                        !(lineNum == span.bodyStartLine && isParameterDefaultOnHeaderLine(line))
                }
            if (insideBody) {
                findings.add(RulesCatalog.R07.toFinding(filePath, lineNum))
            }
        }
    }
}
