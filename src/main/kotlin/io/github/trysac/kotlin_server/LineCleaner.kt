package io.github.trysac.kotlin_server

/**
 * Blanks out comments and string contents so rules only see executable code.
 *
 * Block comments become spaces, string bodies become `x`, and `//` comments end the line.
 */
internal class LineCleaner {
    private var inBlockComment = false
    private var inString = false

    /** Returns [lines] with comments and string contents neutralised, keeping line count and columns. */
    fun clean(lines: List<String>): List<String> = lines.map { cleanLine(it) }

    private fun cleanLine(line: String): String {
        val sb = StringBuilder(line.length)
        inString = false
        var i = 0
        while (i < line.length && !isLineComment(line, i)) {
            i += consume(sb, line, i)
        }
        return sb.toString()
    }

    private fun isLineComment(
        line: String,
        i: Int,
    ): Boolean = !inBlockComment && !inString && line.startsWith("//", i)

    private fun consume(
        sb: StringBuilder,
        line: String,
        i: Int,
    ): Int {
        val ch = line[i]
        val hasNext = i + 1 < line.length
        val next = if (hasNext) line[i + 1] else NUL
        return when {
            inBlockComment -> blockStep(sb, ch, next)
            inString -> stringStep(sb, ch, hasNext)
            else -> codeStep(sb, ch, next)
        }
    }

    private fun blockStep(
        sb: StringBuilder,
        ch: Char,
        next: Char,
    ): Int {
        if (ch == '*' && next == '/') {
            inBlockComment = false
            sb.append("  ")
            return 2
        }
        sb.append(' ')
        return 1
    }

    private fun stringStep(
        sb: StringBuilder,
        ch: Char,
        hasNext: Boolean,
    ): Int {
        if (ch == '\\' && hasNext) {
            sb.append("  ")
            return 2
        }
        if (ch == '"') {
            inString = false
            sb.append('"')
        } else {
            sb.append('x')
        }
        return 1
    }

    private fun codeStep(
        sb: StringBuilder,
        ch: Char,
        next: Char,
    ): Int {
        if (ch == '/' && next == '*') {
            inBlockComment = true
            sb.append("  ")
            return 2
        }
        if (ch == '"') {
            inString = true
        }
        sb.append(ch)
        return 1
    }

    private companion object {
        private const val NUL: Char = '\u0000'
    }
}
