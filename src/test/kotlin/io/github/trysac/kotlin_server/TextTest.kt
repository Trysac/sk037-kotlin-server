package io.github.trysac.kotlin_server

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

/** Tests of the [Text] and exception helpers. */
class TextTest {
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = ["'  Hello World '|hello world", "ABC|abc", "'\tx\n'|x"])
    fun trimsAndLowercases(
        input: String,
        want: String,
    ) {
        assertEquals(want, Text.normalize(input))
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "   ", "\t\n"])
    fun rejectsBlankInput(input: String) {
        val error = assertThrows<BlankInputException> { Text.normalize(input) }
        assertEquals("input is blank", error.message)
        assertEquals("ERR_BLANK_INPUT", error.code)
    }

    @Test
    fun rejectsOversizedInputAndSanitizesLongErrorMessages() {
        val huge = "a".repeat(70_000)
        val error = assertThrows<InputLimitExceededException> { Text.normalize(huge) }
        assertEquals("ERR_LIMIT_EXCEEDED", error.code)

        val longMsgException = UsageException("x".repeat(250))
        assertTrue(longMsgException.message!!.length <= 200)
        assertTrue(longMsgException.message!!.endsWith("..."))
    }
}
