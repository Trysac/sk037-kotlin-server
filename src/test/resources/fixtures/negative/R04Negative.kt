package fixtures.negative

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path

class NonBlockingSuspendWorker(
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun waitAndRead(path: Path): String {
        delay(250)
        return withContext(ioDispatcher) {
            Files.readString(path)
        }
    }
}
