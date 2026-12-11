package junjange.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import junjange.core.domain.model.ThemeMode
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

/**
 * 앱의 모든 창이 고른 테마를 따르게 한다. 그래야 SwiftUI 셸의 탭 바·상단 바·번호 담기 전체 화면과 시스템 알림 창이
 * Compose 화면과 같은 테마로 보인다. 시스템이면 지정을 풀어 폰 설정에 돌려준다(우주의 법칙과 같은 방식).
 * 상태 바 글자 색도 창의 테마를 따라 바뀐다.
 */
@Composable
actual fun PlatformThemeEffect(
    mode: ThemeMode,
    darkTheme: Boolean,
) {
    SideEffect {
        val style =
            when (mode) {
                ThemeMode.System -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
                ThemeMode.Light -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
                ThemeMode.Dark -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
            }
        UIApplication.sharedApplication.connectedScenes.forEach { scene ->
            (scene as? UIWindowScene)?.windows?.forEach { window ->
                (window as? UIWindow)?.let { if (it.overrideUserInterfaceStyle != style) it.overrideUserInterfaceStyle = style }
            }
        }
    }
}
