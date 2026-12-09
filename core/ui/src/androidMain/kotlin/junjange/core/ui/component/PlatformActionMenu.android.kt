package junjange.core.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import junjange.core.designsystem.components.PressEffect
import junjange.core.designsystem.components.pressable
import junjange.core.designsystem.theme.LottoSpacing
import kotlinx.coroutines.launch

/** 누를 수 없는 항목의 투명도. M3 비활성 기준값. */
private const val DISABLED_ROW_ALPHA = 0.38f

/**
 * Android: Material 3 바텀시트. 창 전체를 덮는 레이어에 떠서 스크림이 탭 바까지 한 번에 덮이고,
 * 바깥 탭/드래그 닫기도 OS 기본 동작을 쓴다.
 */
@Composable
internal actual fun PlatformActionMenu(
    title: String,
    actions: List<MenuAction>,
    modifier: Modifier,
    content: @Composable (open: () -> Unit) -> Unit,
) {
    var isOpen by remember { mutableStateOf(false) }
    Box(modifier) { content { isOpen = true } }
    if (isOpen) {
        ActionSheet(title = title, actions = actions, onDismissRequest = { isOpen = false })
    }
}

/**
 * 항목을 고르면 시트가 닫히는 애니메이션이 끝난 뒤에 동작을 실행한다. 바로 실행하면
 * 다음 화면(입력 화면/사진 선택기)이 닫히는 시트와 겹쳐 올라와 두 겹이 동시에 움직인다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActionSheet(
    title: String,
    actions: List<MenuAction>,
    onDismissRequest: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    fun select(action: () -> Unit) {
        scope.launch {
            sheetState.hide()
            onDismissRequest()
            action()
        }
    }

    ModalBottomSheet(onDismissRequest = onDismissRequest, sheetState = sheetState) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            Text(
                modifier = Modifier.fillMaxWidth().padding(horizontal = LottoSpacing.lg),
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(LottoSpacing.base))
            actions.forEachIndexed { index, action ->
                if (action.destructive && index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = LottoSpacing.sm),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
                ActionRow(action = action, onClick = { select(action.onClick) })
            }
            Spacer(modifier = Modifier.height(LottoSpacing.sm))
        }
    }
}

@Composable
private fun ActionRow(
    action: MenuAction,
    onClick: () -> Unit,
) {
    val tint = if (action.destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    // 누를 수 없을 때는 아이콘과 글자를 함께 흐리게 둔다. 한쪽만 흐리면 색이 바랜 것처럼 보인다.
    val contentColor = if (action.enabled) tint else tint.copy(alpha = DISABLED_ROW_ALPHA)
    ListItem(
        // 시트 안의 줄은 눌러도 바로 다른 화면이 뜨므로 효과는 옅은 면 하나로 충분하다.
        modifier =
            Modifier.pressable(
                onClick = onClick,
                effect = PressEffect.Highlight,
                shape = RectangleShape,
                enabled = action.enabled,
            ),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { Icon(painter = action.icon, contentDescription = null, tint = contentColor) },
        headlineContent = {
            Text(text = action.title, style = MaterialTheme.typography.bodyLarge, color = contentColor)
        },
    )
}
