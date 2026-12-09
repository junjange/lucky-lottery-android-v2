package junjange.feature.splash

import junjange.core.ui.base.BaseViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow

class SplashViewModel : BaseViewModel() {
    private val _effect = Channel<SplashContract.Effect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        launch {
            delay(SPLASH_TIME)
            _effect.send(SplashContract.Effect.NavigateToMain)
        }
    }

    companion object {
        // 로고를 알아볼 만큼만 보인다. iOS는 런치 스크린 뒤에 이 시간이 더 붙어서 2초는 길었다.
        private const val SPLASH_TIME = 1000L
    }
}
