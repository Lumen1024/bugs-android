package com.lumen.bugs_android.util

import kotlin.coroutines.cancellation.CancellationException

/**
 * Аналог [runCatching] для suspend-кода.
 *
 * Отличие: [CancellationException] пробрасывается дальше, а не заворачивается в
 * `Result.failure`. Иначе отмена корутины (уход с экрана, отмена job'а) съедается
 * и корутина продолжает выполняться вместо того, чтобы завершиться.
 */
suspend inline fun <T> runCatchingSuspend(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (error: Throwable) {
    Result.failure(error)
}
