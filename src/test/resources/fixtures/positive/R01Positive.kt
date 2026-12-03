package fixtures.positive

import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class OrderFireAndForget {
    fun auditOrder(orderId: String) {
        GlobalScope.launch {
            println(orderId)
        }
    }
}
