package fixtures.negative

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun runOrderScopedServiceAudit(
    service: OrderScopedService,
    orderId: String,
) = service.auditOrder(orderId)

class OrderScopedService(
    private val applicationScope: CoroutineScope,
) {
    fun auditOrder(orderId: String) {
        applicationScope.launch {
            println(orderId)
        }
    }
}
