package junjange.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp

/** 회색 링 지름과 두께. */
private val SpinnerSize = 24.dp
private val SpinnerStroke = 2.5.dp

/** 링이 내려오는 최대 거리. */
private val SpinnerTravel = 56.dp

/** 내용이 링 아래로 비켜나는 여백. 링 위 여백(8)과 링과 내용 사이(8)를 더한 값. */
private val ContentGap = 16.dp

/**
 * 당겨서 새로고침. 바탕·그림자 없는 얇은 회색 링 하나를 쓴다.
 *
 * 예전에는 Material 원판(흰 원 + 그림자)이 떴고, 처음 열 때나 탭에 돌아올 때의 새로고침에도 위에 나타나
 * 스켈레톤과 겹쳤다. 링은 사용자가 직접 당겼을 때만 보이고, 그 밖의 불러오기는 스켈레톤이 알린다.
 *
 * 당기는 만큼 내용도 함께 내려가서 링은 내용 위의 빈자리에 선다. 예전에는 링만 내용 위에 떠 있어서,
 * 새로고침하는 동안 위아래로 움직이면 링과 글자가 겹쳤다.
 *
 * @param isRefreshing 지금 불러오는 중인지. 당겨서 시작한 불러오기일 때만 링으로 보인다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LottoPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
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
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                            .graphicsLayer {
                                alpha = fraction
                                translationY = (SpinnerTravel * fraction).toPx() - SpinnerSize.toPx()
                            },
                ) {
                    if (showing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(SpinnerSize),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            strokeWidth = SpinnerStroke,
                            trackColor = Color.Transparent,
                        )
                    } else {
                        CircularProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier.size(SpinnerSize),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            strokeWidth = SpinnerStroke,
                            trackColor = Color.Transparent,
                        )
                    }
                }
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
                        translationY = (SpinnerTravel + ContentGap).toPx() * fraction
                    },
            content = content,
        )
    }
}
