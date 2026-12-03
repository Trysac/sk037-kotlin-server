package fixtures.negative

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class OrderScopedService(
    private val applicationScope: CoroutineScope,
) {
    fun auditOrder(orderId: String) {
        applicationScope.launch {
            println(orderId)
        }
    }
}
