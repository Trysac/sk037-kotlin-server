package fixtures.positive

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun runHardcodedDispatcherRepository(
    repo: HardcodedDispatcherRepository,
    id: String,
): suspend () -> String = { repo.loadUser(id) }

class HardcodedDispatcherRepository {
    suspend fun loadUser(id: String): String =
        withContext(Dispatchers.IO) {
            "user-$id"
        }
}
