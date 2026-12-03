package fixtures.positive

import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

fun runOrderFireAndForget(
    target: OrderFireAndForget,
    id: String,
) = target.auditOrder(id)

class OrderFireAndForget {
    fun auditOrder(orderId: String) {
        GlobalScope.launch {
            println(orderId)
        }
    }
}
