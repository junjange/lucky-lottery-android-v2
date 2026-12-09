package junjange.core.data.util

import kotlin.coroutines.cancellation.CancellationException

/**
 * [runCatching] for suspend code. `runCatching` also catches [CancellationException], which turns a
 * cancelled coroutine (screen left, newer request started) into an ordinary failure: the caller then
 * shows an error message for something the user never saw fail, and the coroutine keeps running
 * instead of stopping. This rethrows cancellation and wraps everything else.
 */
@Suppress("TooGenericExceptionCaught")
suspend fun <T> suspendRunCatching(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }
