# Deep-Dive Reference: SK037-R01 through SK037-R07

## SK037-R01 — Eliminate `GlobalScope`

### Before
```kotlin
fun notifyWebhook(payload: String) {
    GlobalScope.launch {
        sendHttp(payload)
    }
}
```

### After
```kotlin
class WebhookNotifier(
    private val appScope: CoroutineScope,
) {
    fun notifyWebhook(payload: String) {
        appScope.launch {
            sendHttp(payload)
        }
    }
}
```

## SK037-R02 — Remove `runBlocking` from Handlers

### Before
```kotlin
suspend fun fetchInvoice(id: String): Invoice =
    runBlocking {
        repo.findById(id)
    }
```

### After
```kotlin
suspend fun fetchInvoice(id: String): Invoice =
    coroutineScope {
        repo.findById(id)
    }
```

## SK037-R03 — Rethrow `CancellationException`

### Before
```kotlin
suspend fun syncProfile(id: String) {
    try {
        remoteClient.sync(id)
    } catch (e: Exception) {
        logger.warn("Sync failed", e)
    }
}
```

### After
```kotlin
suspend fun syncProfile(id: String) {
    try {
        remoteClient.sync(id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        logger.warn("Sync failed", e)
    }
}
```

## SK037-R04 — Isolate Blocking Calls on Injected IO Dispatcher

### Before
```kotlin
suspend fun archiveReport(path: Path, body: String) {
    Thread.sleep(100)
    Files.writeString(path, body)
}
```

### After
```kotlin
suspend fun archiveReport(path: Path, body: String, ioDispatcher: CoroutineDispatcher) {
    delay(100)
    withContext(ioDispatcher) {
        Files.writeString(path, body)
    }
}
```

## SK037-R05 — Guard `Flow` with `flowOn` and `catch`

### Before
```kotlin
fun readLinesFlow(path: Path): Flow<String> = flow {
    Files.readAllLines(path).forEach { emit(it) }
}
```

### After
```kotlin
fun readLinesFlow(path: Path, ioDispatcher: CoroutineDispatcher): Flow<String> =
    flow {
        Files.readAllLines(path).forEach { emit(it) }
    }.catch { e ->
        if (e is CancellationException) throw e
        emit("")
    }.flowOn(ioDispatcher)
```

## SK037-R06 — Structured Scope Ownership

### Before
```kotlin
fun enqueueAudit(event: String) {
    CoroutineScope(SupervisorJob()).launch {
        auditRepo.save(event)
    }
}
```

### After
```kotlin
suspend fun enqueueAudit(event: String) = coroutineScope {
    launch {
        auditRepo.save(event)
    }
}
```

## SK037-R07 — Constructor-Injected `CoroutineDispatcher`

### Before
```kotlin
class LedgerDao {
    suspend fun queryBalance(accountId: String): Long =
        withContext(Dispatchers.IO) {
            blockingSelect(accountId)
        }
}
```

### After
```kotlin
class LedgerDao(
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun queryBalance(accountId: String): Long =
        withContext(ioDispatcher) {
            blockingSelect(accountId)
        }
}
```
