package fixtures.negative

import kotlinx.coroutines.coroutineScope

class SuspendController {
    suspend fun handleOrder(id: String): String =
        coroutineScope {
            id.trim()
        }
}
