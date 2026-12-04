package io.github.trysac.kotlin_server

/** Regular expressions shared by the analyzer rules. */
internal object Patterns {
    val GLOBAL_SCOPE = Regex("""\bGlobalScope\s*\.\s*(launch|async)\b""")
    val RUN_BLOCKING = Regex("""\brunBlocking\s*(\(|\{|<)""")
    val FUN_DECL = Regex("""\bfun\b""")
    val SUSPEND_FUN = Regex("""\bsuspend\s+(?:[A-Za-z0-9_<>.,?\s]+\s+)?fun\b""")
    val HANDLER_LINE =
        Regex(
            """(@(GetMapping|PostMapping|PutMapping|DeleteMapping|PatchMapping|RequestMapping|MessageMapping)\b|""" +
                """\b(get|post|put|delete|patch|head|options|webSocket)\s*\(\s*"[^"]*"\s*\)\s*\{)""",
        )
    val CATCH_BROAD =
        Regex(
            """\bcatch\s*\(\s*([A-Za-z0-9_]+)\s*:\s*""" +
                """(Exception|Throwable|java\.lang\.Exception|java\.lang\.Throwable)\s*\)""",
        )
    val RETHROW_CANCELLATION = Regex("""(CancellationException|ensureActive\s*\()""")
    val BLOCKING_CALL =
        Regex(
            """(\bThread\.sleep\s*\(|\bDriverManager\.getConnection\s*\(|\bjdbcTemplate\.|""" +
                """\bPreparedStatement\.|\bResultSet\.|\.executeQuery\s*\(|\.executeUpdate\s*\(|""" +
                """\bFiles\.(readAllBytes|readString|write|writeString|newInputStream|""" +
                """newOutputStream|lines|copy|move|delete)\s*\(|""" +
                """\bFileInputStream\s*\(|\bFileOutputStream\s*\(|\bFileReader\s*\(|\bFileWriter\s*\(|""" +
                """\.readText\s*\(|\.writeText\s*\(|\.readBytes\s*\(|\.writeBytes\s*\()""",
        )
    val WITH_CONTEXT_DEFAULT = Regex("""\bwithContext\s*\(\s*Dispatchers\.Default\s*\)""")
    val WITH_CONTEXT_IO =
        Regex(
            """\bwithContext\s*\([^)]*""" +
                """(\bDispatchers\.IO\b|[A-Za-z0-9_]*([iI]o|IO|blocking|Blocking)[A-Za-z0-9_]*)""",
        )
    val FLOW_BUILDER = Regex("""\b(flow|channelFlow|callbackFlow)\s*\{""")
    val FLOW_OPERATOR = Regex("""\.(flowOn|catch)\s*(\(|\{)""")
    val ORPHAN_LAUNCH =
        Regex(
            """(\bCoroutineScope\s*\((?:[^()]|\([^()]*\))*\)\s*\.\s*(launch|async)\b|""" +
                """\b(Job|SupervisorJob)\s*\(\s*\)\s*\.\s*(launch|async)\b|""" +
                """\bDispatchers\.(Default|IO|Main|Unconfined)\s*\.\s*(launch|async)\b)""",
        )
    val HARDCODED_IO = Regex("""\bDispatchers\.IO\b""")
    val COROUTINE_BUILDER =
        Regex(
            """\b(launch|async|withContext|coroutineScope|supervisorScope|flow|channelFlow|callbackFlow)""" +
                """\s*(\([^)]*\)\s*)?\{""",
        )
}

/** Converts rule metadata into a [Finding] at [line] of [file]. */
internal fun RuleMetadata.toFinding(
    file: String,
    line: Int,
): Finding =
    Finding(
        ruleId = id,
        file = file,
        line = line,
        severity = severity,
        message = message,
        suggestedFix = suggestedFix,
    )
