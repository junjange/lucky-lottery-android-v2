package junjange.core.designsystem.components.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import junjange.core.designsystem.components.LottoButton
import junjange.core.designsystem.components.lottoButtonColors
import junjange.core.designsystem.components.lottoWeakButtonColors
import junjange.core.designsystem.theme.LottoShapeTokens
import junjange.core.designsystem.theme.LottoSpacing
import junjange.core.designsystem.theme.keepWords

/** 창 모서리. 시트 위쪽 모서리와 같다. */
private val DialogShape = RoundedCornerShape(24.dp)

/** 창 양옆 화면 여백. */
private val DialogMargin = 24.dp

/** 버튼 높이. 창 안이라 화면 하단 버튼(56)보다 한 단 낮다. */
private val DialogButtonHeight = 52.dp

/**
 * 확인/취소 두 갈래 알림 창. 화면에 들어오면 뜨고, 빠지면 닫힌다.
 *
 * 제목, 설명, 그리고 [취소(회색)] [확인] 두 버튼을 나란히 둔다. 두 OS가 같은 창을 쓴다.
 * 예전에는 OS 알림 창(iOS UIAlertController, Android Material AlertDialog)이라 두 OS의 모양과
 * 버튼 순서가 달랐고, 앱의 다른 부분(시트, 버튼)과 결이 맞지 않았다.
 *
 * 바깥을 누르거나 뒤로 가기를 하면 취소와 같다.
 *
 * @param destructive 되돌릴 수 없는 동작(삭제, 나가기)이면 true. 확인 버튼을 빨강으로 칠한다.
 */
@Composable
fun LottoTwoButtonDialog(
    title: String,
    content: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    destructive: Boolean = false,
) {
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = DialogMargin),
            shape = DialogShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                modifier =
                    Modifier.padding(
                        start = LottoSpacing.lg,
                        end = LottoSpacing.lg,
                        top = LottoSpacing.xl,
                        bottom = LottoSpacing.base,
                    ),
            ) {
                Text(
                    text = title.keepWords(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(LottoSpacing.sm))
                Text(
                    text = content.keepWords(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(LottoSpacing.xl))
                Row(horizontalArrangement = Arrangement.spacedBy(LottoSpacing.sm)) {
                    LottoButton(
                        modifier = Modifier.weight(1f).height(DialogButtonHeight),
                        onClick = onCancel,
                        shape = LottoShapeTokens.button,
                        colors = lottoWeakButtonColors(),
                    ) {
                        Text(text = cancelText, style = MaterialTheme.typography.titleMedium)
                    }
                    LottoButton(
                        modifier = Modifier.weight(1f).height(DialogButtonHeight),
                        onClick = onConfirm,
                        shape = LottoShapeTokens.button,
                        colors =
                            if (destructive) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                )
                            } else {
                                lottoButtonColors()
                            },
                    ) {
                        Text(text = confirmText, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
