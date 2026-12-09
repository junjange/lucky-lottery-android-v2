package junjange.core.ui.component

import junjange.core.designsystem.components.LottoButton
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** OS 위임형 디자인 시스템: M3 기본 Button을 사용한다 (primary 자동 적용). */
@Composable
fun LottoRoundedCornerButton(
    modifier: Modifier = Modifier,
    buttonText: String,
    isEnabled: Boolean = true,
    onClick: () -> Unit,
) {
    LottoButton(
        onClick = onClick,
        modifier = modifier,
        enabled = isEnabled,
    ) {
        Text(text = buttonText)
    }
}
