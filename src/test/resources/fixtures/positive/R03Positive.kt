package fixtures.positive

fun runSwallowingService(
    service: SwallowingService,
    accountId: String,
): suspend () -> Unit = { service.syncAccount(accountId) }

class SwallowingService {
    suspend fun syncAccount(accountId: String) {
        try {
            println(accountId)
        } catch (e: Exception) {
            println("failed: ${e.message}")
        }
    }
}
