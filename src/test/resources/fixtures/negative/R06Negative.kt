package fixtures.negative

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class StructuredJobSpawner {
    suspend fun dispatchTelemetry(payload: String) =
        coroutineScope {
            launch {
                println(payload)
            }
        }
}
