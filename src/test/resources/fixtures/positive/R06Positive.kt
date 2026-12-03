package fixtures.positive

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class OrphanJobSpawner {
    fun dispatchTelemetry(payload: String) {
        CoroutineScope(Job()).launch {
            println(payload)
        }
    }
}
