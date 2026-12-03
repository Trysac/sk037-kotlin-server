package fixtures.positive

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

fun runOrphanJobSpawner(
    spawner: OrphanJobSpawner,
    payload: String,
) = spawner.dispatchTelemetry(payload)

class OrphanJobSpawner {
    fun dispatchTelemetry(payload: String) {
        CoroutineScope(Job()).launch {
            println(payload)
        }
    }
}
