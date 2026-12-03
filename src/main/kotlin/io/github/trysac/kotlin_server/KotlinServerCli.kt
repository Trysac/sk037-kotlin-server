package io.github.trysac.kotlin_server

import java.nio.file.Paths

/**
 * Outcome of executing a `kotlin-server` CLI command.
 *
 * @property exitCode Process exit code (`0` clean, `1` findings, `2` usage error).
 * @property stdout Standard output content.
 * @property stderr Standard error content.
 */
public data class CliResult(
    public val exitCode: Int,
    public val stdout: String,
    public val stderr: String,
)

/**
 * Command-line interface for `kotlin-server`.
 *
 * Supported syntax:
 * `kotlin-server check <path> [--format json|md] [--framework ktor|spring|auto]`
 */
public object KotlinServerCli {
    /** Exit code when no findings are reported. */
    public const val EXIT_OK: Int = 0

    /** Exit code when one or more findings are reported. */
    public const val EXIT_FINDINGS: Int = 1

    /** Exit code when CLI arguments or target paths are invalid. */
    public const val EXIT_USAGE_ERROR: Int = 2

    private const val USAGE_TEXT: String =
        "Usage: kotlin-server check <path> [--format json|md] [--framework ktor|spring|auto]\n"

    /**
     * Runs the CLI with [args] without terminating the JVM.
     */
    public fun run(args: Array<String>): CliResult =
        try {
            executeParsed(args.toList())
        } catch (e: KotlinServerException) {
            CliResult(
                exitCode = EXIT_USAGE_ERROR,
                stdout = "",
                stderr = "Error (${e.code}): ${e.message}\n$USAGE_TEXT",
            )
        }

    private data class CliOptions(
        val targetPath: String,
        val format: OutputFormat,
        val framework: Framework,
    )

    private fun parseOptions(args: List<String>): CliOptions {
        if (args.isEmpty()) {
            throw UsageException("Missing command. Expected 'check'.")
        }
        if (args[0] != "check") {
            throw UsageException("Unknown command: '${args[0]}'. Expected 'check'.")
        }

        var targetPath: String? = null
        var format = OutputFormat.JSON
        var framework = Framework.AUTO

        var i = 1
        while (i < args.size) {
            val token = args[i]
            when {
                token == "--format" -> {
                    val next =
                        args.getOrNull(i + 1)
                            ?: throw UsageException("Missing value for --format (expected json|md)")
                    format = OutputFormat.fromCli(next)
                    i += 2
                }

                token == "--framework" -> {
                    val next =
                        args.getOrNull(i + 1)
                            ?: throw UsageException("Missing value for --framework (expected ktor|spring|auto)")
                    framework = Framework.fromCli(next)
                    i += 2
                }

                token.startsWith("-") -> {
                    throw UsageException("Unknown option: '$token'")
                }

                targetPath != null -> {
                    throw UsageException("Multiple paths provided: '$targetPath' and '$token'")
                }

                else -> {
                    targetPath = token
                    i++
                }
            }
        }
        val resolved = targetPath ?: throw UsageException("Missing <path> argument for 'check'.")
        return CliOptions(resolved, format, framework)
    }

    private fun executeParsed(args: List<String>): CliResult {
        if (args.any { it == "--help" || it == "-h" }) {
            return CliResult(exitCode = EXIT_OK, stdout = USAGE_TEXT, stderr = "")
        }
        val options = parseOptions(args)
        val report = KotlinCoroutineAnalyzer.scanPath(Paths.get(options.targetPath), options.framework)
        val formatted = ReportFormatter.format(report, options.format)
        val exitCode = if (report.findings.isEmpty()) EXIT_OK else EXIT_FINDINGS
        return CliResult(exitCode = exitCode, stdout = formatted, stderr = "")
    }
}
