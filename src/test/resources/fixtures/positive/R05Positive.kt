package fixtures.positive

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

fun runUnprotectedFlowProducer(producer: UnprotectedFlowProducer): Flow<Int> = producer.invoiceEvents()

class UnprotectedFlowProducer {
    fun invoiceEvents(): Flow<Int> =
        flow {
            emit(1)
            emit(2)
        }
}
