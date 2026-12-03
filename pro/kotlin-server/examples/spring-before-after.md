# Spring Controller & Flow Service: Before and After

## Before (Violates SK037-R03, SK037-R05, SK037-R06)

```kotlin
package example.spring

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class ReportController {
    @GetMapping("/reports")
    suspend fun triggerReport(): String {
        try {
            CoroutineScope(Job()).launch {
                println("generating report")
            }
            return "ok"
        } catch (e: Exception) {
            return "error"
        }
    }

    fun streamMetrics(): Flow<Int> = flow {
        emit(42)
    }
}
```

## After (Clean Structured Concurrency)

```kotlin
package example.spring

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class ReportController(
    private val ioDispatcher: CoroutineDispatcher,
) {
    @GetMapping("/reports")
    suspend fun triggerReport(): String =
        try {
            coroutineScope {
                launch {
                    println("generating report")
                }
            }
            "ok"
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            "error"
        }

    fun streamMetrics(): Flow<Int> =
        flow {
            emit(42)
        }.catch { e ->
            if (e is CancellationException) throw e
            emit(0)
        }.flowOn(ioDispatcher)
}
```
