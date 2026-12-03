package fixtures.negative

import kotlin.coroutines.cancellation.CancellationException

suspend fun invokeRethrowingService(
    service: RethrowingService,
    accountId: String,
) = service.syncAccount(accountId)

class RethrowingService {
    suspend fun syncAccount(accountId: String) {
        try {
            println(accountId)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            println("failed: ${e.message}")
        }
    }
}
