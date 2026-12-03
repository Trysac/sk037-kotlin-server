# Ktor Service: Before and After

## Before (Violates SK037-R01, SK037-R02, SK037-R03, SK037-R04, SK037-R07)

```kotlin
package example.ktor

import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

fun Route.orderRoutes() {
    post("/orders") {
        runBlocking {
            try {
                Thread.sleep(50)
                withContext(Dispatchers.IO) {
                    println("persisting order")
                }
                GlobalScope.launch {
                    println("sending audit")
                }
            } catch (e: Exception) {
                println("error: ${e.message}")
            }
        }
    }
}
```

## After (Clean Structured Concurrency)

```kotlin
package example.ktor

import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun Route.orderRoutes(
    ioDispatcher: CoroutineDispatcher,
    auditScope: CoroutineScope,
) {
    post("/orders") {
        try {
            delay(50)
            withContext(ioDispatcher) {
                println("persisting order")
            }
            auditScope.launch {
                println("sending audit")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("error: ${e.message}")
        }
    }
}
```
