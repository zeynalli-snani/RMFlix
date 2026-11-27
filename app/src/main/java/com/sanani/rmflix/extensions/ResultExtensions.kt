package com.sanani.rmflix.extensions

import kotlin.coroutines.cancellation.CancellationException

// like runCatching but lets coroutine cancellation pass through
suspend inline fun <T> runSuspendCatching(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
