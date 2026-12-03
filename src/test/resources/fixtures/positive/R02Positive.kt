package fixtures.positive

import io.ktor.server.routing.get
import kotlinx.coroutines.runBlocking

fun runBlockingController(
    controller: BlockingController,
    id: String,
): suspend () -> String = { controller.handleOrder(id) }

class BlockingController {
    suspend fun handleOrder(id: String): String =
        runBlocking {
            id.trim()
        }

    fun configureRoutes() {
        get("/orders") {
            runBlocking {
                println("handling request")
            }
        }
    }
}
