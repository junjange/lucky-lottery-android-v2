package junjange.core.designsystem.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import junjange.core.designsystem.components.DefaultPressIndication
import junjange.core.domain.model.ThemeMode

/**
 * 앱 테마.
 *
 * 커스텀 컴포넌트를 만들지 않고 OS 기본 컴포넌트를 쓰는 대신,
 * 색·타이포·모서리 세 가지 토큰만 M3 슬롯에 주입해 룩을 만든다.
 * 간격은 컴포넌트가 아니라 화면이 정하므로 [LottoSpacing]에서 직접 가져다 쓴다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LottoTheme(
    darkTheme: Boolean = isDarkFor(LottoThemeMode.mode, isSystemInDarkTheme()),
    content: @Composable () -> Unit,
) {
    PlatformThemeEffect(LottoThemeMode.mode, darkTheme)

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = rememberLottoTypography(),
        shapes = LottoShapes,
    ) {
        // 리플을 끄고 앱의 누름 효과를 쓴다(템플릿 docs/DESIGN.md 3장). Material 부품은 리플을 직접 그리므로
        // LocalRippleConfiguration으로 끄고, 부품마다 Modifier.pressFeedback으로 효과를 단다.
        // 효과를 고르지 않은 clickable은 LocalIndication(내용만 흐려짐)을 쓴다.
        CompositionLocalProvider(
            LocalRippleConfiguration provides null,
            LocalIndication provides DefaultPressIndication,
            content = content,
        )
    }
}

/** 설정 > 화면 테마에 따른 다크 여부. 시스템이면 폰 설정을 따른다. */
fun isDarkFor(
    mode: ThemeMode,
    systemDark: Boolean,
): Boolean =
    when (mode) {
        ThemeMode.System -> systemDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

/**
 * Compose 색 말고 OS가 그리는 것도 같은 테마로 맞춘다. Android는 상태 바·내비게이션 바 아이콘 색,
 * iOS는 앱의 모든 창(SwiftUI 탭 바·상단 바·전체 화면·시스템 알림 창). [mode]가 시스템이면 폰 설정에 돌려준다.
 */
@Composable
expect fun PlatformThemeEffect(
    mode: ThemeMode,
    darkTheme: Boolean,
)

object LottoTheme {
    /** 간격 토큰. `LottoTheme.spacing.base` 처럼 쓴다. */
    val spacing: LottoSpacing
        get() = LottoSpacing
}
