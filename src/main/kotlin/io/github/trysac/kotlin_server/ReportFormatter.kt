package io.github.trysac.kotlin_server

/**
 * Deterministic formatter for [ScanReport] in JSON and Markdown formats.
 */
public object ReportFormatter {
    /**
     * Formats [report] according to [format].
     */
    public fun format(
        report: ScanReport,
        format: OutputFormat,
    ): String =
        when (format) {
            OutputFormat.JSON -> formatJson(report)
            OutputFormat.MD -> formatMarkdown(report)
        }

    /**
     * Formats [report] as deterministic, pretty-printed JSON.
     */
    public fun formatJson(report: ScanReport): String {
        val sorted = report.findings.sorted()
        val errorCount = sorted.count { it.severity == Severity.ERROR }
        val warningCount = sorted.count { it.severity == Severity.WARNING }
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"framework\": \"").append(escapeJson(report.framework.cliValue)).append("\",\n")
        sb.append("  \"detectedFramework\": \"").append(escapeJson(report.detectedFramework)).append("\",\n")
        sb.append("  \"summary\": {\n")
        sb.append("    \"total\": ").append(sorted.size).append(",\n")
        sb.append("    \"errors\": ").append(errorCount).append(",\n")
        sb.append("    \"warnings\": ").append(warningCount).append("\n")
        sb.append("  },\n")
        if (sorted.isEmpty()) {
            sb.append("  \"findings\": []\n")
        } else {
            sb.append("  \"findings\": [\n")
            for ((idx, f) in sorted.withIndex()) {
                sb.append("    {\n")
                sb.append("      \"ruleId\": \"").append(escapeJson(f.ruleId)).append("\",\n")
                sb.append("      \"file\": \"").append(escapeJson(f.file)).append("\",\n")
                sb.append("      \"line\": ").append(f.line).append(",\n")
                sb.append("      \"severity\": \"").append(escapeJson(f.severity.label)).append("\",\n")
                sb.append("      \"message\": \"").append(escapeJson(f.message)).append("\",\n")
                sb.append("      \"suggestedFix\": \"").append(escapeJson(f.suggestedFix)).append("\"\n")
                sb.append("    }")
                if (idx < sorted.size - 1) {
                    sb.append(',')
                }
                sb.append('\n')
            }
            sb.append("  ]\n")
        }
        sb.append("}\n")
        return sb.toString()
    }

    /**
     * Formats [report] as a deterministic Markdown report.
     */
    public fun formatMarkdown(report: ScanReport): String {
        val sorted = report.findings.sorted()
        val sb = StringBuilder()
        sb.append("# kotlin-server Report\n\n")
        sb.append("- **Framework mode**: `").append(report.framework.cliValue).append("`\n")
        sb.append("- **Detected framework**: `").append(report.detectedFramework).append("`\n")
        sb.append("- **Total findings**: ").append(sorted.size).append("\n\n")
        if (sorted.isEmpty()) {
            sb.append("No findings detected.\n")
            return sb.toString()
        }
        sb.append("| Rule | Location | Severity | Message | Suggested Fix |\n")
        sb.append("|---|---|---|---|---|\n")
        for (f in sorted) {
            sb
                .append("| `")
                .append(f.ruleId)
                .append("` | `")
                .append(f.file)
                .append(':')
                .append(f.line)
                .append("` | `")
                .append(f.severity.label)
                .append("` | ")
                .append(escapeMd(f.message))
                .append(" | ")
                .append(escapeMd(f.suggestedFix))
                .append(" |\n")
        }
        return sb.toString()
    }

    private fun escapeJson(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun escapeMd(value: String): String = value.replace("|", "\\|")
}
