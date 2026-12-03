package pro.testcases

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

class SampleViolations {
    fun r01() {
        GlobalScope.launch { println("r01") }
    }

    suspend fun r02r03r04r07() {
        runBlocking { println("r02") }
        try {
            Thread.sleep(10)
            withContext(Dispatchers.IO) {
                println("r07")
            }
        } catch (e: Exception) {
            println(e.message)
        }
    }

    fun r05(): Flow<Int> = flow {
        emit(1)
    }

    fun r06() {
        CoroutineScope(Job()).launch { println("r06") }
    }
}
