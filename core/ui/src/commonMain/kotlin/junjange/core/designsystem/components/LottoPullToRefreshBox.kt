package junjange.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 회색 스피너 지름과 두께. */
private val SpinnerSize = 24.dp
private val SpinnerStroke = 2.5.dp

/** 새로고침하는 동안 내용이 비켜나는 높이. 스피너가 위아래 12씩 여백을 두고 들어갈 만큼만 연다. */
private val RefreshGap = 48.dp

/**
 * 당겨서 새로고침. iOS 기본 새로고침(UIRefreshControl)처럼 그린다. TDS에는 이 부품이 없어서 OS 기본을 따른다.
 *
 * - 당기는 만큼 내용이 내려가고, 비운 자리 가운데에 바탕·그림자 없는 회색 스피너가 나타난다.
 * - 스피너는 처음부터 돈다. 당긴 정도는 진하기로만 보인다. 예전에는 원이 당긴 만큼 채워지는 링(Android
 *   Material 방식)이었다.
 * - 새로고침하는 동안에는 스피너가 들어갈 만큼(48)만 비워 둔다. 예전에는 72를 비워 빈자리가 커 보였다.
 *
 * 스피너는 사용자가 직접 당겼을 때만 보이고, 처음 열 때나 탭에 돌아올 때의 불러오기는 스켈레톤이 알린다.
 *
 * @param isRefreshing 지금 불러오는 중인지. 당겨서 시작한 불러오기일 때만 스피너로 보인다.
 * @param indicatorTopInset 이 상자가 상태 바 밑에서 시작하면 상태 바 높이. 스피너를 그만큼 내려 상태 바에
 *   가리지 않게 한다(홈처럼 내용이 상태 바 밑까지 그려지는 화면).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LottoPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorTopInset: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    var pulled by remember { mutableStateOf(false) }
    LaunchedEffect(isRefreshing) { if (!isRefreshing) pulled = false }
    val showing = pulled && isRefreshing
    val state = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = showing,
        onRefresh = {
            pulled = true
            onRefresh()
        },
        modifier = modifier,
        state = state,
        indicator = {
            val fraction = if (showing) 1f else state.distanceFraction.coerceIn(0f, 1f)
            if (fraction > 0f) {
                CircularProgressIndicator(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .size(SpinnerSize)
                            .graphicsLayer {
                                alpha = fraction
                                // 비운 자리(RefreshGap * fraction)의 가운데에 선다.
                                translationY = (indicatorTopInset + (RefreshGap * fraction - SpinnerSize) / 2).toPx()
                            },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    strokeWidth = SpinnerStroke,
                    trackColor = Color.Transparent,
                )
            }
        },
    ) {
        // 겉 상자 크기 그대로 잘라 두어 내려간 내용이 아래 탭 바나 광고 자리로 넘치지 않는다.
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .graphicsLayer {
                        val fraction = if (showing) 1f else state.distanceFraction.coerceIn(0f, 1f)
                        translationY = RefreshGap.toPx() * fraction
                    },
            content = content,
        )
    }
}
