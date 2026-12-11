package junjange.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * 탭 화면이 상태 바와 탭 바 밑으로 스크롤되게 하는 부품. 템플릿 docs/DESIGN.md 4장과
 * compose-multiplatform-template `TopBarScaffold.kt`(StatusBarFade)를 따른다.
 *
 * - 위: 스크롤 내용이 상태 바 밑으로 지나가고, 상태 바 자리에는 바탕색 그라데이션을 깔아 시계와 겹쳐
 *   읽히지 않게 한다(Android edge-to-edge의 status bar protection, iOS scroll edge effect 흉내).
 * - 아래(iOS): 탭 화면을 탭 바 높이만큼 통째로 줄이지 않는다. 그러면 바 위에서 내용이 뚝 끊긴다.
 *   내용은 바 밑까지 이어지고, 바 높이([LocalTabBarSpace])는 스크롤 안쪽 아래 여백으로 둬서 마지막 줄만
 *   바 위에서 멈춘다. FAB와 스낵바처럼 바닥에 붙는 것만 그만큼 띄운다.
 */

/**
 * 탭 화면 아래에서 비워 둘 높이. iOS는 셸(IosShell)이 탭 바와 홈 인디케이터 높이를 넣고,
 * Android는 Material 탭 바가 불투명하게 자리를 차지하므로 0이다.
 */
val LocalTabBarSpace = compositionLocalOf { 0.dp }

/** 탭 화면 스크롤 맨 위에서 비워 둘 상태 바 높이. */
@Composable
fun statusBarTop(): Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

/**
 * 상태 바 밑으로 지나가는 내용을 흐리게 가린다. 스크롤 내용 위(Box의 마지막 자식)에 둔다.
 * 쉬고 있는 내용은 덮지 않는다(상태 바 높이만큼만 그린다).
 */
@Composable
fun StatusBarFade(modifier: Modifier = Modifier) {
    EdgeFade(height = statusBarTop(), fromTop = true, modifier = modifier)
}

/**
 * 바 자리(위 또는 아래)에 바탕색 그라데이션. 바 바깥쪽 끝은 내용을 완전히 가리고 안쪽으로 갈수록 투명해진다.
 *
 * @param solid 바 높이 중 내용을 완전히 가리는 비율(바 바깥쪽부터).
 */
@Composable
fun EdgeFade(
    height: Dp,
    fromTop: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    solid: Float = EDGE_SOLID,
) {
    val bg = color
    val clear = bg.copy(alpha = 0f)
    val brush =
        if (fromTop) {
            Brush.verticalGradient(0f to bg, solid to bg, 1f to clear)
        } else {
            Brush.verticalGradient(0f to clear, 1f - solid to bg, 1f to bg)
        }
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clearAndSetSemantics {}
            .background(brush),
    )
}

/** 바 높이 중 내용을 완전히 가리는 비율(바 바깥쪽부터). 템플릿과 같은 값. */
private const val EDGE_SOLID = 0.6f

/**
 * 탭 바 자리에서 내용을 완전히 가리는 비율(바 아래쪽부터). 우주의 법칙 TabBarFade와 같게, 바 위쪽 가장자리에서는
 * 투명하고 바 높이의 70% 지점부터 바탕색으로 덮는다.
 */
const val TAB_BAR_FADE_SOLID = 0.3f
