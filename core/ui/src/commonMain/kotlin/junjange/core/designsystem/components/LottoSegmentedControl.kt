package junjange.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import junjange.core.ui.resources.Res
import junjange.core.ui.resources.a11y_selected
import org.jetbrains.compose.resources.stringResource

/** 바탕 안쪽 여백. 고른 칸이 바탕 위에 떠 보이게 한다. */
private val TrackPadding = 3.dp

/** 칸 높이. 바탕 여백을 더하면 46dp라 최소 터치 크기에 가깝다. */
private val SegmentHeight = 40.dp

private val TrackShape = RoundedCornerShape(12.dp)
private val SegmentShape = RoundedCornerShape(9.dp)

/**
 * 몇 가지 중 하나를 고르는 세그먼트. 회색 바탕 안에서 고른 칸만 흰 면으로 떠오른다.
 *
 * 예전에는 Material 세그먼트 버튼이라 고른 칸이 브랜드 초록으로 꽉 차고 칸마다 테두리가 있었다.
 * 고르는 부품이 화면에서 가장 진한 색을 가져가서 정작 번호와 버튼보다 먼저 눈에 들어왔다.
 *
 * @param isEnabled 칸마다 누를 수 있는지. 누를 수 없는 칸은 글자를 흐리게 둔다.
 */
@Composable
fun LottoSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: (Int) -> Boolean = { true },
) {
    val selectedLabel = stringResource(Res.string.a11y_selected)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(TrackShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(TrackPadding)
                .selectableGroup(),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val enabled = isEnabled(index)
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(SegmentHeight)
                        .then(if (selected) Modifier.shadow(1.dp, SegmentShape) else Modifier)
                        .clip(SegmentShape)
                        .background(if (selected) MaterialTheme.colorScheme.surfaceBright else Color.Transparent)
                        // 누르면 바로 고른 칸이 옮겨 가므로 따로 누름 효과를 두지 않는다(템플릿 DESIGN.md 3장).
                        // iOS 화면 낭독기는 selectable의 선택 상태를 읽지 않아 고른 칸을 글로도 알린다.
                        .semantics { if (selected) stateDescription = selectedLabel }
                        .selectable(
                            selected = selected,
                            enabled = enabled,
                            role = Role.RadioButton,
                            interactionSource = null,
                            indication = null,
                            onClick = { onSelect(index) },
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                        when {
                            !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = DISABLED_ALPHA)
                            selected -> MaterialTheme.colorScheme.onSurface
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    maxLines = 1,
                )
            }
        }
    }
}

private const val DISABLED_ALPHA = 0.38f
