package junjange.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import junjange.core.designsystem.theme.BrandPrimary
import junjange.core.designsystem.theme.keepWords

/** 토스트 바탕. 밝은 화면에서는 거의 검은 남색을 80%로 깐다. */
private val ToastBackground = Color(0xCC000C1E)

/** 다크 모드 토스트 바탕. 어두운 바탕 위에서는 검은 토스트가 묻혀서 바탕보다 밝은 회색을 쓴다. */
private val DarkToastBackground = Color(0xF24A4A57)

/** 실패 아이콘 색. */
private val ToastErrorColor = Color(0xFFF04452)

private val ToastShape = RoundedCornerShape(18.dp)

/** 바탕이 이보다 어두우면 다크 모드로 본다. */
private const val DARK_LUMINANCE = 0.5f

private val ToastIconSize = 20.dp

/** 토스트 한 장의 내용. 실패면 아이콘이 빨간 느낌표가 된다. */
private class ToastVisuals(
    override val message: String,
    val isError: Boolean,
) : SnackbarVisuals {
    override val actionLabel: String? = null
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Short
}

/** [LottoToastHost]에 토스트를 띄운다. 앞의 것이 떠 있으면 사라진 뒤에 뜬다. */
suspend fun SnackbarHostState.showToast(
    message: String,
    isError: Boolean = false,
) {
    showSnackbar(ToastVisuals(message = message, isError = isError))
}

/**
 * 아래에 잠깐 떴다 사라지는 알림. 글자에 맞춘 폭의 둥근 어두운 면에 왼쪽 아이콘을 둔다.
 *
 * 예전에는 Material 스낵바라 화면 폭을 다 쓰는 직사각형이었다. 상태 관리(줄 세우기, 시간)는
 * [SnackbarHostState]를 그대로 쓰고 모양만 바꾼다.
 */
@Composable
fun LottoToastHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        val isError = (data.visuals as? ToastVisuals)?.isError ?: false
        val isDark = MaterialTheme.colorScheme.surface.luminance() < DARK_LUMINANCE
        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
            Row(
                modifier =
                    Modifier
                        .wrapContentWidth()
                        .background(if (isDark) DarkToastBackground else ToastBackground, ToastShape)
                        .padding(start = 14.dp, end = 18.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(ToastIconSize)
                            .background(if (isError) ToastErrorColor else BrandPrimary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isError) Icons.Rounded.PriorityHigh else Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = data.visuals.message.keepWords(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                )
            }
        }
    }
}
