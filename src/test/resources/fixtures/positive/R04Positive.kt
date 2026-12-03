package fixtures.positive

import java.nio.file.Files
import java.nio.file.Path

class BlockingSuspendWorker {
    suspend fun waitAndRead(path: Path): String {
        Thread.sleep(250)
        return Files.readString(path)
    }
}
