package fixtures.negative

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

suspend fun invokeStructuredJob(
    spawner: StructuredJobSpawner,
    payload: String,
) = spawner.dispatchTelemetry(payload)

class StructuredJobSpawner {
    suspend fun dispatchTelemetry(payload: String) =
        coroutineScope {
            launch {
                println(payload)
            }
        }
}
