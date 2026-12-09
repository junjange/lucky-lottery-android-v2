package junjange.core.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

abstract class BaseViewModel : ViewModel() {
    protected inline val TAG get() = this::class.simpleName ?: "ViewModel"

    protected fun launch(
        context: CoroutineContext = EmptyCoroutineContext,
        start: CoroutineStart = CoroutineStart.DEFAULT,
        block: suspend CoroutineScope.() -> Unit,
    ): Job {
        val exceptionHandler =
            CoroutineExceptionHandler { _, throwable ->
                handleException(throwable)
            }
        return viewModelScope.launch(
            context = context + exceptionHandler,
            start = start,
            block = block,
        )
    }

    protected open fun handleException(throwable: Throwable) {
        if (throwable is CancellationException) return
        // 릴리스 빌드에서는 남기지 않는다(템플릿 docs/SECURITY.md 1장 로깅).
        if (isDebugLoggingEnabled) println("$TAG: ${throwable.stackTraceToString()}")
    }

    companion object {
        /** 앱 시작 때 디버그 빌드에서만 켠다(Android App, iOS KoinHelper). */
        var isDebugLoggingEnabled: Boolean = false
    }
}
