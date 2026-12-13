package junjange.core.designsystem.theme

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import junjange.core.domain.model.ThemeMode

/**
 * 상태 바·내비게이션 바 아이콘을 밝은 화면에서는 어둡게, 어두운 화면에서는 밝게 둔다. 창 바탕색도 맞춘다.
 * 화면 테마를 폰 설정과 다르게 고르면 OS가 정한 아이콘 색이 화면과 어긋나므로 직접 정한다.
 */
@Composable
actual fun PlatformThemeEffect(
    mode: ThemeMode,
    darkTheme: Boolean,
) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        var context = view.context
        while (context is ContextWrapper && context !is Activity) context = context.baseContext
        val window = (context as? Activity)?.window ?: return@SideEffect
        val scheme = if (darkTheme) DarkColorScheme else LightColorScheme
        window.decorView.setBackgroundColor(scheme.background.toArgb())
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }
}
