package io.github.trysac.kotlin_server

/** Tracks brace depth across lines and reports when the first opened block closes. */
internal class BraceCounter {
    private var depth = 0
    private var opened = false

    /** Feeds [line]; returns true when the first opened block closes on it. */
    fun feed(line: String): Boolean = line.any { accept(it) }

    private fun accept(ch: Char): Boolean {
        when (ch) {
            '{' -> open()
            '}' -> depth--
        }
        return ch == '}' && opened && depth <= 0
    }

    private fun open() {
        depth++
        opened = true
        if (depth > KotlinCoroutineAnalyzer.MAX_BRACE_DEPTH) {
            throw InputLimitExceededException(
                "Brace nesting depth exceeds maximum of ${KotlinCoroutineAnalyzer.MAX_BRACE_DEPTH}",
            )
        }
    }
}
