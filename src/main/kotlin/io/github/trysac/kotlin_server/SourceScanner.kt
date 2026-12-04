package io.github.trysac.kotlin_server

import java.io.File
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

/** Reads `.kt` sources from disk and resolves which framework they target. */
internal object SourceScanner {
    /** Loads every `.kt` file under [target] as (display path, content) pairs, sorted by path. */
    fun load(target: Path): List<Pair<String, String>> {
        val root = target.toFile()
        if (!root.exists()) {
            usage("Path does not exist: '${normalizePath(target)}'")
        }
        val ktFiles = collectKotlinFiles(root)
        checkFileCount(ktFiles.size)
        return ktFiles.map { normalizeFilePath(root, it) to readSource(root, it) }
    }

    /** Returns the framework label reported for [requested] over the given [sources]. */
    fun resolveFramework(
        requested: Framework,
        sources: List<String>,
    ): String =
        when (requested) {
            Framework.KTOR -> "ktor"
            Framework.SPRING -> "spring"
            Framework.AUTO -> detectFramework(sources)
        }

    private fun detectFramework(sources: List<String>): String {
        val hasKtor = sources.any { it.contains("io.ktor.") || it.contains("routing {") }
        val hasSpring =
            sources.any {
                it.contains("org.springframework.") || it.contains("@RestController") ||
                    it.contains("@GetMapping")
            }
        return when {
            hasKtor && !hasSpring -> "ktor"
            hasSpring && !hasKtor -> "spring"
            hasKtor && hasSpring -> "ktor+spring"
            else -> "generic"
        }
    }

    private fun checkFileCount(count: Int) {
        if (count > KotlinCoroutineAnalyzer.MAX_FILES_SCANNED) {
            limit(
                "Directory contains $count Kotlin files, " +
                    "exceeding limit of ${KotlinCoroutineAnalyzer.MAX_FILES_SCANNED}",
            )
        }
    }

    private fun readSource(
        root: File,
        ktFile: File,
    ): String {
        val size = Files.size(ktFile.toPath())
        if (size > KotlinCoroutineAnalyzer.MAX_FILE_BYTES) {
            limit(
                "File '${normalizeFilePath(root, ktFile)}' is $size bytes, " +
                    "exceeding limit of ${KotlinCoroutineAnalyzer.MAX_FILE_BYTES}",
            )
        }
        return Files.readString(ktFile.toPath(), StandardCharsets.UTF_8)
    }

    private fun collectKotlinFiles(root: File): List<File> {
        if (root.isFile && !root.name.endsWith(".kt")) {
            usage("Expected a .kt file or directory, got: '${root.name}'")
        }
        if (root.isFile) {
            return listOf(root)
        }
        return root
            .walkTopDown()
            .filter { it.isFile && it.name.endsWith(".kt") }
            .sortedBy { it.path.replace('\\', '/') }
            .toList()
    }

    private fun normalizeFilePath(
        root: File,
        target: File,
    ): String =
        if (root.isFile) {
            target.name.replace('\\', '/')
        } else {
            root
                .toPath()
                .relativize(target.toPath())
                .toString()
                .replace('\\', '/')
        }

    private fun normalizePath(path: Path): String = path.toString().replace('\\', '/')

    private fun usage(message: String): Nothing = throw UsageException(message)

    private fun limit(message: String): Nothing = throw InputLimitExceededException(message)
}
