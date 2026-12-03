package fixtures.positive

import java.nio.file.Path

fun runBlockingSuspendWorker(
    worker: BlockingSuspendWorker,
    path: Path,
): suspend () -> String = { worker.waitAndRead(path) }

class BlockingSuspendWorker {
    suspend fun waitAndRead(path: Path): String {
        Thread.sleep(250)
        return java.nio.file.Files
            .readString(path)
    }
}
