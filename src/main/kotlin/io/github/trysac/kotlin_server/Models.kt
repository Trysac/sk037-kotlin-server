package io.github.trysac.kotlin_server

/**
 * Severity level of a static analysis finding.
 *
 * @property label Lowercase wire representation.
 */
public enum class Severity(
    public val label: String,
) {
    /** Blocking issue. */
    ERROR("error"),

    /** Advisory issue. */
    WARNING("warning"),
}

/**
 * Target server framework mode.
 *
 * @property cliValue Lowercase CLI option value.
 */
public enum class Framework(
    public val cliValue: String,
) {
    /** Ktor routing and handlers. */
    KTOR("ktor"),

    /** Spring annotated handlers. */
    SPRING("spring"),

    /** Detect the framework from the sources. */
    AUTO("auto"),
    ;

    /** Factory helpers. */
    public companion object {
        /**
         * Parses a framework name from CLI input.
         *
         * @throws UsageException if [raw] does not match a known framework
         */
        public fun fromCli(raw: String): Framework =
            entries.firstOrNull { it.cliValue == raw.trim().lowercase() }
                ?: throw UsageException("Unknown --framework value: '$raw' (expected ktor|spring|auto)")
    }
}

/**
 * Output format for the CLI report.
 *
 * @property cliValue Lowercase CLI option value.
 */
public enum class OutputFormat(
    public val cliValue: String,
) {
    /** Deterministic JSON format. */
    JSON("json"),

    /** Markdown table format. */
    MD("md"),
    ;

    /** Factory helpers. */
    public companion object {
        /**
         * Parses an output format from CLI input.
         *
         * @throws UsageException if [raw] does not match `json` or `md`
         */
        public fun fromCli(raw: String): OutputFormat =
            entries.firstOrNull { it.cliValue == raw.trim().lowercase() }
                ?: throw UsageException("Unknown --format value: '$raw' (expected json|md)")
    }
}

/**
 * Metadata describing one rule in the `SK037` catalog.
 *
 * @property id Stable rule identifier (`SK037-R01` .. `SK037-R07`).
 * @property title Short human-readable title.
 * @property severity Default severity level.
 * @property message Diagnostic summary.
 * @property suggestedFix Recommended remediation.
 */
public data class RuleMetadata(
    public val id: String,
    public val title: String,
    public val severity: Severity,
    public val message: String,
    public val suggestedFix: String,
)

/**
 * A single static analysis finding in a Kotlin source file.
 *
 * @property ruleId Stable rule identifier.
 * @property file POSIX-normalized path of the analyzed file.
 * @property line 1-based line number.
 * @property severity Severity of the finding.
 * @property message Human-readable problem description.
 * @property suggestedFix Actionable fix suggestion.
 */
public data class Finding(
    public val ruleId: String,
    public val file: String,
    public val line: Int,
    public val severity: Severity,
    public val message: String,
    public val suggestedFix: String,
) : Comparable<Finding> {
    override fun compareTo(other: Finding): Int =
        compareValuesBy(
            this,
            other,
            Finding::file,
            Finding::line,
            Finding::ruleId,
            Finding::message,
        )
}

/**
 * Result of scanning a file or directory tree.
 *
 * @property framework Framework setting used for the scan.
 * @property detectedFramework Resolved framework (`ktor`, `spring`, or `generic`).
 * @property findings Deterministically sorted list of findings.
 */
public data class ScanReport(
    public val framework: Framework,
    public val detectedFramework: String,
    public val findings: List<Finding>,
)
