package fixtures.positive

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UnprotectedFlowProducer {
    fun invoiceEvents(): Flow<Int> =
        flow {
            emit(1)
            emit(2)
        }
}
