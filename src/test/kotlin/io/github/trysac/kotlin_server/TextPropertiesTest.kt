package io.github.trysac.kotlin_server

import net.jqwik.api.Arbitraries
import net.jqwik.api.Arbitrary
import net.jqwik.api.ForAll
import net.jqwik.api.Property
import net.jqwik.api.Provide
import org.junit.jupiter.api.Assertions.assertEquals

/** Property-based tests for [Text] and [KotlinCoroutineAnalyzer] determinism. */
class TextPropertiesTest {
    @Property
    fun normalizeIsIdempotent(
        @ForAll("nonBlankStrings") value: String,
    ) {
        val once = Text.normalize(value)
        val twice = Text.normalize(once)
        assertEquals(once, twice)
    }

    @Property
    fun analyzerOutputIsByteIdenticalAcrossTwoRuns(
        @ForAll("kotlinSnippets") snippet: String,
    ) {
        val first = KotlinCoroutineAnalyzer.analyzeSource(snippet, "Sample.kt", Framework.AUTO)
        val second = KotlinCoroutineAnalyzer.analyzeSource(snippet, "Sample.kt", Framework.AUTO)
        val report1 = ReportFormatter.formatJson(ScanReport(Framework.AUTO, "generic", first))
        val report2 = ReportFormatter.formatJson(ScanReport(Framework.AUTO, "generic", second))
        assertEquals(report1, report2)
    }

    @Provide
    fun nonBlankStrings(): Arbitrary<String> =
        Arbitraries
            .strings()
            .alpha()
            .ofMinLength(1)
            .ofMaxLength(40)

    @Provide
    fun kotlinSnippets(): Arbitrary<String> =
        Arbitraries.of(
            "suspend fun clean() { withContext(ioDispatcher) { delay(10) } }",
            "fun leak() { GlobalScope.launch { println(1) } }",
            "suspend fun handler() { runBlocking { println(1) } }",
            "suspend fun risky() { try { work() } catch (e: Exception) { log(e) } }",
            "suspend fun safe() { try { work() } catch (e: Exception) { if (e is CancellationException) throw e } }",
            "suspend fun sleeper() { Thread.sleep(100) }",
            "fun stream() = flow { emit(1) }",
            "fun orphan() { CoroutineScope(Job()).launch { work() } }",
            "suspend fun hardcoded() { withContext(Dispatchers.IO) { work() } }",
        )
}
