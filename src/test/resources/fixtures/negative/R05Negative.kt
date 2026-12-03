package fixtures.negative

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

fun getInvoiceEvents(producer: ProtectedFlowProducer): Flow<Int> = producer.invoiceEvents()

class ProtectedFlowProducer(
    private val ioDispatcher: CoroutineDispatcher,
) {
    fun invoiceEvents(): Flow<Int> =
        flow {
            emit(1)
            emit(2)
        }.catch { emit(-1) }
            .flowOn(ioDispatcher)
}
