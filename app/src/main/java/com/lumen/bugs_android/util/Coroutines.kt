package com.lumen.bugs_android.util

import kotlin.coroutines.cancellation.CancellationException

suspend inline fun <T> runCatchingSuspend(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (error: Throwable) {
    Result.failure(error)
}
