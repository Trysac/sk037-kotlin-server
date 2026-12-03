package fixtures.negative

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class InjectedDispatcherRepository(
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun loadUser(id: String): String =
        withContext(ioDispatcher) {
            "user-$id"
        }
}
