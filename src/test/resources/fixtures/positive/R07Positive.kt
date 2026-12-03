package fixtures.positive

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HardcodedDispatcherRepository {
    suspend fun loadUser(id: String): String =
        withContext(Dispatchers.IO) {
            "user-$id"
        }
}
