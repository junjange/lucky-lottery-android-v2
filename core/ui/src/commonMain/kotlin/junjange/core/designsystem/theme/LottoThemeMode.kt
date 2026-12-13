package junjange.core.designsystem.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import junjange.core.domain.model.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * 설정 > 화면 테마를 모든 화면이 함께 읽는 곳. iOS는 화면(탭)마다 Compose 뷰가 따로라서, 고른 값을 화면마다
 * 들고 있지 않고 여기 한 곳에 둔다(우주의 법칙 AppTheme와 같은 방식).
 */
object LottoThemeMode {
    var mode: ThemeMode by mutableStateOf(ThemeMode.System)
        private set

    /** 저장된 값을 첫 화면 전에 바로 쓰고, 이후 바뀌면 따라간다. 앱이 잠깐 다른 테마로 열리지 않는다. */
    fun follow(
        source: StateFlow<ThemeMode>,
        scope: CoroutineScope,
    ) {
        mode = source.value
        scope.launch { source.collect { mode = it } }
    }
}
