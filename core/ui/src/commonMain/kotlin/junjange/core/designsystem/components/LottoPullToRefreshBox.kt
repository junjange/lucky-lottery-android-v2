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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 회색 스피너 지름과 두께. */
private val SpinnerSize = 24.dp
private val SpinnerStroke = 2.5.dp

/** 새로고침하는 동안 내용이 비켜나는 높이. 스피너가 위아래 12씩 여백을 두고 들어갈 만큼만 연다. */
private val RefreshGap = 48.dp

/**
 * 당겨서 새로고침. iOS 기본 새로고침(UIRefreshControl)처럼 그린다.
 *
 * - 당기는 만큼 내용이 내려가고, 비운 자리 가운데에 바탕·그림자 없는 회색 스피너가 나타난다.
 * - 스피너는 처음부터 돈다. 당긴 정도는 진하기로만 보인다. 예전에는 원이 당긴 만큼 채워지는 링(Android
 *   Material 방식)이었다.
 * - 새로고침하는 동안에는 스피너가 들어갈 만큼(48)만 비워 둔다. 예전에는 72를 비워 빈자리가 커 보였다.
 * - 새로고침하는 동안 목록을 올리면 빈자리와 스피너가 내용과 함께 먼저 올라가고, 맨 위로 다시 내리면 돌아온다.
 *   iOS에서 스피너가 스크롤 내용의 일부인 것과 같다. 예전에는 스피너와 빈자리가 제자리에 남았다.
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
    val gapPx = with(LocalDensity.current) { RefreshGap.toPx() }
    // 새로고침하는 동안 사용자가 스크롤로 밀어 올린 만큼(0..gapPx). 빈자리에서 이만큼을 뺀다.
    var scrolledAway by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(state) {
        snapshotFlow { state.distanceFraction }.collect { if (it == 0f) scrolledAway = 0f }
    }
    val followScroll =
        remember(showing, gapPx) {
            object : NestedScrollConnection {
                // 위로 올릴 때: 내용보다 빈자리를 먼저 접는다.
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (!showing || available.y >= 0f) return Offset.Zero
                    val take = minOf(gapPx - scrolledAway, -available.y)
                    scrolledAway += take
                    return Offset(0f, -take)
                }

                // 맨 위에서 더 내릴 때: 접힌 빈자리를 다시 연다.
                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (!showing || available.y <= 0f) return Offset.Zero
                    val give = minOf(scrolledAway, available.y)
                    scrolledAway -= give
                    return Offset(0f, give)
                }
            }
        }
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
            val gap = (gapPx * fraction - scrolledAway).coerceAtLeast(0f)
            if (gap > 0f) {
                CircularProgressIndicator(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .size(SpinnerSize)
                            .graphicsLayer {
                                alpha = gap / gapPx
                                // 비운 자리(gap)의 가운데에 선다.
                                translationY = indicatorTopInset.toPx() + (gap - SpinnerSize.toPx()) / 2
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
                    .nestedScroll(followScroll)
                    .graphicsLayer {
                        val fraction = if (showing) 1f else state.distanceFraction.coerceIn(0f, 1f)
                        translationY = (gapPx * fraction - scrolledAway).coerceAtLeast(0f)
                    },
            content = content,
        )
    }
}
