package io.github.trysac.kotlin_server

/** Text helpers of this library. */
public object Text {
    private const val MAX_TEXT_LENGTH: Int = 65_536

    /**
     * Trims surrounding whitespace and lower-cases [input].
     *
     * @throws BlankInputException when nothing is left after trimming, instead of an empty string
     * @throws InputLimitExceededException when [input] exceeds the maximum length
     */
    public fun normalize(input: String): String {
        if (input.length > MAX_TEXT_LENGTH) {
            throw InputLimitExceededException("input exceeds maximum length of $MAX_TEXT_LENGTH characters")
        }
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            throw BlankInputException()
        }
        return trimmed.lowercase()
    }
}
