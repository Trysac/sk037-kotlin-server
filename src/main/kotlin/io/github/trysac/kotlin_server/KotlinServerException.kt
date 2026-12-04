package io.github.trysac.kotlin_server

/**
 * Base exception for the `kotlin-server` library with a stable machine-readable [code].
 *
 * @property code Stable error code for programmatic handling.
 */
public open class KotlinServerException(
    public val code: String,
    message: String,
) : IllegalArgumentException(sanitizeMessage(message)) {
    /** Message helpers. */
    public companion object {
        private const val TRUNCATE_TAIL_LENGTH: Int = 3
        private const val MAX_MESSAGE_LENGTH: Int = 200

        /**
         * Truncates error messages to [MAX_MESSAGE_LENGTH] characters.
         */
        public fun sanitizeMessage(raw: String): String =
            if (raw.length <= MAX_MESSAGE_LENGTH) {
                raw
            } else {
                raw.substring(0, MAX_MESSAGE_LENGTH - TRUNCATE_TAIL_LENGTH) + "..."
            }
    }
}

/**
 * Thrown when CLI arguments or options are invalid.
 */
public class UsageException(
    message: String,
) : KotlinServerException("ERR_USAGE", message)

/**
 * Thrown when input exceeds a configured size or file count limit.
 */
public class InputLimitExceededException(
    message: String,
) : KotlinServerException("ERR_LIMIT_EXCEEDED", message)
