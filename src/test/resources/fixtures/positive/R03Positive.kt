package fixtures.positive

class SwallowingService {
    suspend fun syncAccount(accountId: String) {
        try {
            println(accountId)
        } catch (e: Exception) {
            println("failed: ${e.message}")
        }
    }
}
