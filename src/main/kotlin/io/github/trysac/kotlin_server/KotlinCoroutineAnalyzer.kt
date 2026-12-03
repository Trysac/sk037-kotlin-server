package io.github.trysac.kotlin_server

import java.io.File
import java.nio.charset.StandardCharsets
import java.nio.file.Files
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

    private val GLOBAL_SCOPE_REGEX = Regex("""\bGlobalScope\s*\.\s*(launch|async)\b""")
    private val RUN_BLOCKING_REGEX = Regex("""\brunBlocking\s*(\(|\{|<)""")
    private val FUN_DECL_REGEX = Regex("""\bfun\b""")
    private val SUSPEND_FUN_REGEX = Regex("""\bsuspend\s+(?:[A-Za-z0-9_<>.,?\s]+\s+)?fun\b""")
    private val HANDLER_LINE_REGEX =
        Regex(
            """(@(GetMapping|PostMapping|PutMapping|DeleteMapping|PatchMapping|RequestMapping|MessageMapping)\b|\b(get|post|put|delete|patch|head|options|webSocket)\s*\(\s*"[^"]*"\s*\)\s*\{)""",
        )
    private val CATCH_BROAD_REGEX =
        Regex(
            """\bcatch\s*\(\s*([A-Za-z0-9_]+)\s*:\s*(Exception|Throwable|java\.lang\.Exception|java\.lang\.Throwable)\s*\)""",
        )
    private val RETHROW_CANCELLATION_REGEX =
        Regex("""(CancellationException|ensureActive\s*\()""")
    private val BLOCKING_CALL_REGEX =
        Regex(
            """(\bThread\.sleep\s*\(|\bDriverManager\.getConnection\s*\(|\bjdbcTemplate\.|\bPreparedStatement\.|\bResultSet\.|\.executeQuery\s*\(|\.executeUpdate\s*\(|\bFiles\.(readAllBytes|readString|write|writeString|newInputStream|newOutputStream|lines|copy|move|delete)\s*\(|\bFileInputStream\s*\(|\bFileOutputStream\s*\(|\bFileReader\s*\(|\bFileWriter\s*\(|\.readText\s*\(|\.writeText\s*\(|\.readBytes\s*\(|\.writeBytes\s*\()""",
        )
    private val WITH_CONTEXT_DEFAULT_REGEX =
        Regex("""\bwithContext\s*\(\s*Dispatchers\.Default\s*\)""")
    private val WITH_CONTEXT_IO_REGEX =
        Regex("""\bwithContext\s*\([^)]*(\bDispatchers\.IO\b|[A-Za-z0-9_]*([iI]o|IO|blocking|Blocking)[A-Za-z0-9_]*)""")
    private val FLOW_BUILDER_REGEX =
        Regex("""\b(flow|channelFlow|callbackFlow)\s*\{""")
    private val FLOW_OPERATOR_REGEX =
        Regex("""\.(flowOn|catch)\s*(\(|\{)""")
    private val ORPHAN_LAUNCH_REGEX =
        Regex(
            """(\bCoroutineScope\s*\([^)]*\)\s*\.\s*(launch|async)\b|\b(Job|SupervisorJob)\s*\(\s*\)\s*\.\s*(launch|async)\b|\bDispatchers\.(Default|IO|Main|Unconfined)\s*\.\s*(launch|async)\b)""",
        )
    private val HARDCODED_IO_REGEX =
        Regex("""\bDispatchers\.IO\b""")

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
        val file = target.toFile()
        if (!file.exists()) {
            throw UsageException("Path does not exist: '${ normalizePath(target) }'")
        }
        val ktFiles = collectKotlinFiles(file)
        if (ktFiles.size > MAX_FILES_SCANNED) {
            throw InputLimitExceededException(
                "Directory contains ${ktFiles.size} Kotlin files, exceeding limit of $MAX_FILES_SCANNED",
            )
        }

        val sources = mutableListOf<Pair<String, String>>()
        for (ktFile in ktFiles) {
            val size = Files.size(ktFile.toPath())
            if (size > MAX_FILE_BYTES) {
                throw InputLimitExceededException(
                    "File '${normalizeFilePath(file, ktFile)}' is $size bytes, exceeding limit of $MAX_FILE_BYTES",
                )
            }
            val content = Files.readString(ktFile.toPath(), StandardCharsets.UTF_8)
            val displayPath = normalizeFilePath(file, ktFile)
            sources.add(displayPath to content)
        }

        val resolvedFramework = resolveFramework(framework, sources.map { it.second })
        val allFindings = mutableListOf<Finding>()
        for ((displayPath, content) in sources) {
            allFindings.addAll(analyzeSource(content, displayPath, framework))
        }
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
        val cleanLines = stripCommentsAndStrings(rawLines)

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
            if (GLOBAL_SCOPE_REGEX.containsMatchIn(line)) {
                findings.add(createFinding(RulesCatalog.R01, filePath, index + 1))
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
            if (!RUN_BLOCKING_REGEX.containsMatchIn(line)) {
                continue
            }
            val lineNum = index + 1
            val enclosing = functionSpans.filter { lineNum in it.startLine..it.endLine }
            val inSuspendOrHandler =
                enclosing.any { it.isSuspend || it.isHandler } ||
                    isInsideKtorRouteBlock(cleanLines, index, framework)
            if (inSuspendOrHandler) {
                findings.add(createFinding(RulesCatalog.R02, filePath, lineNum))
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
            val match = CATCH_BROAD_REGEX.find(line) ?: continue
            val exceptionVar = match.groupValues[1]
            val lineNum = index + 1
            val inSuspendContext =
                functionSpans.any { it.isSuspend && lineNum in it.startLine..it.endLine } ||
                    isInsideCoroutineBlock(cleanLines, index)
            if (!inSuspendContext) {
                continue
            }
            val catchEndIndex = findBlockEndLineIndex(cleanLines, index)
            val catchBody = cleanLines.subList(index, catchEndIndex + 1).joinToString("\n")
            val hasPriorCancellationCatch =
                hasPrecedingCancellationCatch(cleanLines, index)
            val rethrowsCancellation =
                RETHROW_CANCELLATION_REGEX.containsMatchIn(catchBody) ||
                    Regex("""\bthrow\s+${Regex.escape(exceptionVar)}\b""").containsMatchIn(catchBody)
            if (!rethrowsCancellation && !hasPriorCancellationCatch) {
                findings.add(createFinding(RulesCatalog.R03, filePath, lineNum))
            }
        }
    }

    private fun checkR04(
        cleanLines: List<String>,
        functionSpans: List<FunctionSpan>,
        filePath: String,
        findings: MutableList<Finding>,
    ) {
        for ((index, line) in cleanLines.withIndex()) {
            if (!BLOCKING_CALL_REGEX.containsMatchIn(line)) {
                continue
            }
            val lineNum = index + 1
            val inSuspend =
                functionSpans.any { it.isSuspend && lineNum in it.startLine..it.endLine } ||
                    isInsideCoroutineBlock(cleanLines, index)
            val inDefaultDispatcher = isInsideBlockMatching(cleanLines, index, WITH_CONTEXT_DEFAULT_REGEX)
            val inIoDispatcher = isInsideBlockMatching(cleanLines, index, WITH_CONTEXT_IO_REGEX)
            val isThreadSleep = line.contains("Thread.sleep(")
            if (inDefaultDispatcher || (inSuspend && (isThreadSleep || !inIoDispatcher))) {
                findings.add(createFinding(RulesCatalog.R04, filePath, lineNum))
            }
        }
    }

    private fun checkR05(
        cleanLines: List<String>,
        filePath: String,
        findings: MutableList<Finding>,
    ) {
        for ((index, line) in cleanLines.withIndex()) {
            if (!FLOW_BUILDER_REGEX.containsMatchIn(line)) {
                continue
            }
            val blockEnd = findBlockEndLineIndex(cleanLines, index)
            val tailEnd = minOf(cleanLines.size - 1, blockEnd + 3)
            val window = cleanLines.subList(index, tailEnd + 1).joinToString("\n")
            if (!FLOW_OPERATOR_REGEX.containsMatchIn(window)) {
                findings.add(createFinding(RulesCatalog.R05, filePath, index + 1))
            }
        }
    }

    private fun checkR06(
        cleanLines: List<String>,
        filePath: String,
        findings: MutableList<Finding>,
    ) {
        for ((index, line) in cleanLines.withIndex()) {
            if (ORPHAN_LAUNCH_REGEX.containsMatchIn(line)) {
                findings.add(createFinding(RulesCatalog.R06, filePath, index + 1))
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
            if (!HARDCODED_IO_REGEX.containsMatchIn(line)) {
                continue
            }
            val lineNum = index + 1
            val insideBody =
                functionSpans.any { span ->
                    lineNum in span.bodyStartLine..span.endLine &&
                        !(lineNum == span.bodyStartLine && isParameterDefaultOnHeaderLine(line))
                }
            if (insideBody) {
                findings.add(createFinding(RulesCatalog.R07, filePath, lineNum))
            }
        }
    }

    private fun isParameterDefaultOnHeaderLine(line: String): Boolean {
        val funIdx = line.indexOf("fun ")
        val ioIdx = line.indexOf("Dispatchers.IO")
        val braceIdx = line.indexOf('{')
        return funIdx >= 0 && ioIdx > funIdx && (braceIdx < 0 || ioIdx < braceIdx)
    }

    private fun hasPrecedingCancellationCatch(
        cleanLines: List<String>,
        catchLineIndex: Int,
    ): Boolean {
        val start = maxOf(0, catchLineIndex - 8)
        for (i in start until catchLineIndex) {
            if (cleanLines[i].contains("CancellationException")) {
                return true
            }
        }
        return false
    }

    private fun isInsideKtorRouteBlock(
        cleanLines: List<String>,
        targetIndex: Int,
        framework: Framework,
    ): Boolean {
        if (framework == Framework.SPRING) {
            return false
        }
        for (i in 0..targetIndex) {
            if (HANDLER_LINE_REGEX.containsMatchIn(cleanLines[i])) {
                val end = findBlockEndLineIndex(cleanLines, i)
                if (targetIndex in i..end) {
                    return true
                }
            }
        }
        return false
    }

    private fun isInsideCoroutineBlock(
        cleanLines: List<String>,
        targetIndex: Int,
    ): Boolean {
        val builderRegex =
            Regex(
                """\b(launch|async|withContext|coroutineScope|supervisorScope|flow|channelFlow|callbackFlow)\s*(\([^)]*\)\s*)?\{""",
            )
        for (i in 0..targetIndex) {
            if (builderRegex.containsMatchIn(cleanLines[i])) {
                val end = findBlockEndLineIndex(cleanLines, i)
                if (targetIndex in i..end) {
                    return true
                }
            }
        }
        return false
    }

    private fun isInsideBlockMatching(
        cleanLines: List<String>,
        targetIndex: Int,
        headerRegex: Regex,
    ): Boolean {
        for (i in 0..targetIndex) {
            if (headerRegex.containsMatchIn(cleanLines[i])) {
                val end = findBlockEndLineIndex(cleanLines, i)
                if (targetIndex in i..end) {
                    return true
                }
            }
        }
        return false
    }

    private fun extractFunctionSpans(cleanLines: List<String>): List<FunctionSpan> {
        val spans = mutableListOf<FunctionSpan>()
        for (i in cleanLines.indices) {
            val line = cleanLines[i]
            if (!FUN_DECL_REGEX.containsMatchIn(line)) {
                continue
            }
            val isSuspend = SUSPEND_FUN_REGEX.containsMatchIn(line)
            val annotationStart = maxOf(0, i - 4)
            val headerWindow = cleanLines.subList(annotationStart, minOf(cleanLines.size, i + 2)).joinToString("\n")
            val isHandler = HANDLER_LINE_REGEX.containsMatchIn(headerWindow)

            var bodyStartLineIndex = i
            while (bodyStartLineIndex < cleanLines.size && !cleanLines[bodyStartLineIndex].contains('{')) {
                if (cleanLines[bodyStartLineIndex].contains('=')) {
                    break
                }
                bodyStartLineIndex++
            }
            if (bodyStartLineIndex >= cleanLines.size) {
                continue
            }
            val endLineIndex =
                if (cleanLines[bodyStartLineIndex].contains('{')) {
                    findBlockEndLineIndex(cleanLines, bodyStartLineIndex)
                } else {
                    bodyStartLineIndex
                }
            spans.add(
                FunctionSpan(
                    startLine = i + 1,
                    bodyStartLine = bodyStartLineIndex + 1,
                    endLine = endLineIndex + 1,
                    isSuspend = isSuspend,
                    isHandler = isHandler,
                ),
            )
        }
        return spans
    }

    private fun findBlockEndLineIndex(
        cleanLines: List<String>,
        startLineIndex: Int,
    ): Int {
        var depth = 0
        var opened = false
        for (i in startLineIndex until cleanLines.size) {
            for (ch in cleanLines[i]) {
                if (ch == '{') {
                    depth++
                    opened = true
                    if (depth > MAX_BRACE_DEPTH) {
                        throw InputLimitExceededException("Brace nesting depth exceeds maximum of $MAX_BRACE_DEPTH")
                    }
                } else if (ch == '}') {
                    depth--
                    if (opened && depth <= 0) {
                        return i
                    }
                }
            }
        }
        return cleanLines.size - 1
    }

    private fun stripCommentsAndStrings(lines: List<String>): List<String> {
        val result = ArrayList<String>(lines.size)
        var inBlockComment = false
        for (line in lines) {
            val sb = StringBuilder(line.length)
            var i = 0
            var inString = false
            while (i < line.length) {
                val ch = line[i]
                val next = if (i + 1 < line.length) line[i + 1] else '\u0000'
                if (inBlockComment) {
                    if (ch == '*' && next == '/') {
                        inBlockComment = false
                        sb.append("  ")
                        i += 2
                    } else {
                        sb.append(' ')
                        i++
                    }
                } else if (inString) {
                    if (ch == '\\' && i + 1 < line.length) {
                        sb.append("  ")
                        i += 2
                    } else if (ch == '"') {
                        inString = false
                        sb.append('"')
                        i++
                    } else {
                        sb.append('x')
                        i++
                    }
                } else {
                    if (ch == '/' && next == '/') {
                        break
                    } else if (ch == '/' && next == '*') {
                        inBlockComment = true
                        sb.append("  ")
                        i += 2
                    } else if (ch == '"') {
                        inString = true
                        sb.append('"')
                        i++
                    } else {
                        sb.append(ch)
                        i++
                    }
                }
            }
            result.add(sb.toString())
        }
        return result
    }

    private fun resolveFramework(
        requested: Framework,
        sources: List<String>,
    ): String {
        if (requested == Framework.KTOR) return "ktor"
        if (requested == Framework.SPRING) return "spring"
        val hasKtor = sources.any { it.contains("io.ktor.") || it.contains("routing {") }
        val hasSpring =
            sources.any {
                it.contains("org.springframework.") || it.contains("@RestController") ||
                    it.contains("@GetMapping")
            }
        return when {
            hasKtor && !hasSpring -> "ktor"
            hasSpring && !hasKtor -> "spring"
            hasKtor && hasSpring -> "ktor+spring"
            else -> "generic"
        }
    }

    private fun collectKotlinFiles(root: File): List<File> {
        if (root.isFile) {
            if (!root.name.endsWith(".kt")) {
                throw UsageException("Expected a .kt file or directory, got: '${root.name}'")
            }
            return listOf(root)
        }
        return root
            .walkTopDown()
            .filter { it.isFile && it.name.endsWith(".kt") }
            .sortedBy { it.path.replace('\\', '/') }
            .toList()
    }

    private fun normalizeFilePath(
        root: File,
        target: File,
    ): String =
        if (root.isFile) {
            target.name.replace('\\', '/')
        } else {
            root
                .toPath()
                .relativize(target.toPath())
                .toString()
                .replace('\\', '/')
        }

    private fun normalizePath(path: Path): String = path.toString().replace('\\', '/')

    private fun createFinding(
        rule: RuleMetadata,
        file: String,
        line: Int,
    ): Finding =
        Finding(
            ruleId = rule.id,
            file = file,
            line = line,
            severity = rule.severity,
            message = rule.message,
            suggestedFix = rule.suggestedFix,
        )

    private data class FunctionSpan(
        val startLine: Int,
        val bodyStartLine: Int,
        val endLine: Int,
        val isSuspend: Boolean,
        val isHandler: Boolean,
    )
}
