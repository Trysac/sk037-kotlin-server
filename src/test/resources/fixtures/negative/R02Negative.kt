package fixtures.negative

import kotlinx.coroutines.coroutineScope

suspend fun invokeSuspendController(
    controller: SuspendController,
    id: String,
) = controller.handleOrder(id)

class SuspendController {
    suspend fun handleOrder(id: String): String =
        coroutineScope {
            id.trim()
        }
}
