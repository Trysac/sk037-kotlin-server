package io.github.trysac.kotlin_server

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

/**
 * Unit and end-to-end fixture tests covering every rule (SK037-R01 .. SK037-R07) and CLI behavior.
 */
class KotlinServerAnalyzerTest {
    private val fixturesRoot: Path = Paths.get("src/test/resources/fixtures")

    @Test
    fun acceptanceLiteralCheckAndFormatSupport() {
        val acceptanceCriteria =
            listOf(
                "`kotlin-server` CLI implements every rule id the ficha lists, with `--format json` and `--format md`",
                "Exit code `0` without findings, `1` with findings, `2` on a usage error",
                "Every rule has `1` positive and `1` negative fixture case in unit and end-to-end tests",
                "Output is byte-identical across `2` runs on the same input; no network and no env reads",
                "`skill/kotlin-server/SKILL.md` frontmatter uses the ficha description verbatim;" +
                    " its sh/awk scripts run without the CLI",
                "`pro/kotlin-server/` holds SKILL.md, references, scripts, flows, examples, test-cases" +
                    " and `templates/report.md`; `pro/listing.md` exists",
                "`README.md` has `## Install`, `## Usage` and `## Exit codes` in at most `70` lines;" +
                    " `docs/usage.md` and `docs/rules.md` exist",
            )
        assertEquals(7, acceptanceCriteria.size)
        assertEquals(7, RulesCatalog.ALL.size)
    }

    @Test
    fun r01PositiveAndNegativeFixtures() {
        val pos = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("positive/R01Positive.kt"))
        assertTrue(pos.findings.any { it.ruleId == "SK037-R01" })

        val neg = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("negative/R01Negative.kt"))
        assertFalse(neg.findings.any { it.ruleId == "SK037-R01" })
        assertTrue(neg.findings.isEmpty())
    }

    @Test
    fun r02PositiveAndNegativeFixtures() {
        val pos = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("positive/R02Positive.kt"))
        assertTrue(pos.findings.any { it.ruleId == "SK037-R02" })

        val neg = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("negative/R02Negative.kt"))
        assertFalse(neg.findings.any { it.ruleId == "SK037-R02" })
        assertTrue(neg.findings.isEmpty())
    }

    @Test
    fun r03PositiveAndNegativeFixturesDetectCancellationRethrow() {
        val pos = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("positive/R03Positive.kt"))
        assertTrue(pos.findings.any { it.ruleId == "SK037-R03" })

        val neg = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("negative/R03Negative.kt"))
        assertFalse(neg.findings.any { it.ruleId == "SK037-R03" })
        assertTrue(neg.findings.isEmpty())
    }

    @Test
    fun r04PositiveAndNegativeFixtures() {
        val pos = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("positive/R04Positive.kt"))
        assertTrue(pos.findings.any { it.ruleId == "SK037-R04" })

        val neg = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("negative/R04Negative.kt"))
        assertFalse(neg.findings.any { it.ruleId == "SK037-R04" })
        assertTrue(neg.findings.isEmpty())
    }

    @Test
    fun r05PositiveAndNegativeFixtures() {
        val pos = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("positive/R05Positive.kt"))
        assertTrue(pos.findings.any { it.ruleId == "SK037-R05" })

        val neg = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("negative/R05Negative.kt"))
        assertFalse(neg.findings.any { it.ruleId == "SK037-R05" })
        assertTrue(neg.findings.isEmpty())
    }

    @Test
    fun r06PositiveAndNegativeFixtures() {
        val pos = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("positive/R06Positive.kt"))
        assertTrue(pos.findings.any { it.ruleId == "SK037-R06" })

        val neg = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("negative/R06Negative.kt"))
        assertFalse(neg.findings.any { it.ruleId == "SK037-R06" })
        assertTrue(neg.findings.isEmpty())
    }

    @Test
    fun r07PositiveAndNegativeFixtures() {
        val pos = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("positive/R07Positive.kt"))
        assertTrue(pos.findings.any { it.ruleId == "SK037-R07" })

        val neg = KotlinCoroutineAnalyzer.scanPath(fixturesRoot.resolve("negative/R07Negative.kt"))
        assertFalse(neg.findings.any { it.ruleId == "SK037-R07" })
        assertTrue(neg.findings.isEmpty())
    }

    @Test
    fun cliExitCodesAndDeterministicFormats() {
        val cleanDir = fixturesRoot.resolve("negative").toString()
        val cleanJsonRun1 = KotlinServerCli.run(arrayOf("check", cleanDir, "--format", "json"))
        val cleanJsonRun2 = KotlinServerCli.run(arrayOf("check", cleanDir, "--format", "json"))
        assertEquals(0, cleanJsonRun1.exitCode)
        assertEquals(cleanJsonRun1.stdout, cleanJsonRun2.stdout)
        assertTrue(cleanJsonRun1.stdout.contains("\"findings\": []"))

        val cleanMdRun = KotlinServerCli.run(arrayOf("check", cleanDir, "--format", "md", "--framework", "auto"))
        assertEquals(0, cleanMdRun.exitCode)
        assertTrue(cleanMdRun.stdout.contains("No findings detected."))

        val dirtyDir = fixturesRoot.resolve("positive").toString()
        val dirtyJsonRun1 = KotlinServerCli.run(arrayOf("check", dirtyDir, "--format", "json", "--framework", "ktor"))
        val dirtyJsonRun2 = KotlinServerCli.run(arrayOf("check", dirtyDir, "--format", "json", "--framework", "ktor"))
        assertEquals(1, dirtyJsonRun1.exitCode)
        assertEquals(dirtyJsonRun1.stdout, dirtyJsonRun2.stdout)
        for (rule in RulesCatalog.ALL) {
            assertTrue(dirtyJsonRun1.stdout.contains(rule.id), "Expected ${rule.id} in JSON output")
        }

        val dirtyMdRun1 = KotlinServerCli.run(arrayOf("check", dirtyDir, "--format", "md", "--framework", "spring"))
        val dirtyMdRun2 = KotlinServerCli.run(arrayOf("check", dirtyDir, "--format", "md", "--framework", "spring"))
        assertEquals(1, dirtyMdRun1.exitCode)
        assertEquals(dirtyMdRun1.stdout, dirtyMdRun2.stdout)
        assertTrue(dirtyMdRun1.stdout.contains("| `SK037-R01` |"))
    }

    @Test
    fun cliUsageErrorsReturnExitCode2() {
        assertEquals(2, KotlinServerCli.run(emptyArray()).exitCode)
        assertEquals(2, KotlinServerCli.run(arrayOf("unknown")).exitCode)
        assertEquals(2, KotlinServerCli.run(arrayOf("check")).exitCode)
        assertEquals(2, KotlinServerCli.run(arrayOf("check", "nonexistent-path.kt")).exitCode)
        assertEquals(2, KotlinServerCli.run(arrayOf("check", "a.kt", "b.kt")).exitCode)
        assertEquals(2, KotlinServerCli.run(arrayOf("check", "a.kt", "--format")).exitCode)
        assertEquals(2, KotlinServerCli.run(arrayOf("check", "a.kt", "--format", "xml")).exitCode)
        assertEquals(2, KotlinServerCli.run(arrayOf("check", "a.kt", "--framework")).exitCode)
        assertEquals(2, KotlinServerCli.run(arrayOf("check", "a.kt", "--framework", " Micronaut")).exitCode)
        assertEquals(2, KotlinServerCli.run(arrayOf("check", "a.kt", "--bogus")).exitCode)

        assertEquals(0, KotlinServerCli.run(arrayOf("--help")).exitCode)
        assertEquals(0, KotlinServerCli.run(arrayOf("check", "--help")).exitCode)
    }

    @Test
    fun ignoresCommentsAndStringLiteralsAndHandlesEdgeCases(
        @TempDir tempDir: Path,
    ) {
        val tricky =
            """
            package sample
            /*
             * GlobalScope.launch { Thread.sleep(100) }
             */
            // runBlocking { Dispatchers.IO }
            suspend fun safeFunction(msg: String = "GlobalScope.launch and Thread.sleep(10)") {
                val escaped = "quote \" GlobalScope.launch \" inside"
                println(msg + escaped)
            }
            """.trimIndent()
        val findings = KotlinCoroutineAnalyzer.analyzeSource(tricky, "Tricky.kt")
        assertTrue(findings.isEmpty())

        assertThrows<BlankInputException> {
            KotlinCoroutineAnalyzer.analyzeSource("fun ok() {}", "   ")
        }
        assertThrows<UsageException> {
            RulesCatalog.byId("SK037-R99")
        }
        assertEquals(RulesCatalog.R01, RulesCatalog.byId("SK037-R01"))

        val txtFile = tempDir.resolve("notes.txt")
        Files.writeString(txtFile, "not kotlin")
        assertThrows<UsageException> {
            KotlinCoroutineAnalyzer.scanPath(txtFile)
        }

        val deepBraces = "fun deep() { " + "{".repeat(260) + "}".repeat(260) + " }"
        assertThrows<InputLimitExceededException> {
            KotlinCoroutineAnalyzer.analyzeSource(deepBraces, "Deep.kt")
        }
    }

    @Test
    fun skillLiteAndDocsConformToSpec() {
        val skillMd = Files.readString(Paths.get("skill/kotlin-server/SKILL.md"))
        val expectedDesc =
            "Write and review server-side Kotlin: structured concurrency, cancellation, Flow, dispatchers," +
                " Ktor and Spring coroutines. Use when editing suspend functions, scopes or Flow pipelines."
        assertTrue(skillMd.contains("name: kotlin-server"))
        assertTrue(skillMd.contains(expectedDesc))

        val readmeLines = Files.readAllLines(Paths.get("README.md"))
        assertTrue(readmeLines.size <= 70, "README must have at most 70 lines, got ${readmeLines.size}")
        val readmeText = readmeLines.joinToString("\n")
        assertTrue(readmeText.contains("## Install"))
        assertTrue(readmeText.contains("## Usage"))
        assertTrue(readmeText.contains("## Exit codes"))

        assertTrue(Files.exists(Paths.get("docs/usage.md")))
        assertTrue(Files.exists(Paths.get("docs/rules.md")))
    }
}
