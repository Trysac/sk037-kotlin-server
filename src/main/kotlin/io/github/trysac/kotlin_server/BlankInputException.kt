package io.github.trysac.kotlin_server

/**
 * Thrown when a required text input is empty or contains only whitespace.
 */
public class BlankInputException(
    message: String = "input is blank",
) : KotlinServerException("ERR_BLANK_INPUT", message)
