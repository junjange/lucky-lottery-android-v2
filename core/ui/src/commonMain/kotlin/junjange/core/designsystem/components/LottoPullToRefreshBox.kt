package junjange.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** 회색 링 지름과 두께. */
private val SpinnerSize = 24.dp
private val SpinnerStroke = 2.5.dp

/** 링이 내려오는 최대 거리. */
private val SpinnerTravel = 56.dp

/**
 * 당겨서 새로고침. 바탕·그림자 없는 얇은 회색 링 하나를 쓴다.
 *
 * 예전에는 Material 원판(흰 원 + 그림자)이 떴고, 처음 열 때나 탭에 돌아올 때의 새로고침에도 위에 나타나
 * 스켈레톤과 겹쳤다. 링은 사용자가 직접 당겼을 때만 보이고, 그 밖의 불러오기는 스켈레톤이 알린다.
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
        content = content,
    )
}
