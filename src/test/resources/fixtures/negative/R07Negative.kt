package fixtures.negative

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

fun runInjectedDispatcherRepository(
    repo: InjectedDispatcherRepository,
    id: String,
): suspend () -> String = { repo.loadUser(id) }

class InjectedDispatcherRepository(
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun loadUser(id: String): String =
        withContext(ioDispatcher) {
            "user-$id"
        }
}
