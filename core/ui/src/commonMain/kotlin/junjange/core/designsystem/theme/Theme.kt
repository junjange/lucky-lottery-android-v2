package junjange.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import junjange.core.designsystem.components.DefaultPressIndication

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
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    PlatformThemeEffect(darkTheme)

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

@Composable
expect fun PlatformThemeEffect(darkTheme: Boolean)

object LottoTheme {
    /** 간격 토큰. `LottoTheme.spacing.base` 처럼 쓴다. */
    val spacing: LottoSpacing
        get() = LottoSpacing
}
