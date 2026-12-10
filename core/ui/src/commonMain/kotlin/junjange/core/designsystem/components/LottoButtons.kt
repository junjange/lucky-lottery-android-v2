package junjange.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

/*
 * Material 부품에 앱의 누름 효과(Pressable.kt)를 단 것. 모양과 색은 Material 그대로이고, 누를 때
 * 리플 대신 템플릿 docs/DESIGN.md 3장의 효과를 쓴다. 화면 코드는 Material 이름 앞에 Lotto만 붙여 쓴다.
 *
 * - 버튼, 카드: Shrink(3% 작아지며 어두워짐)
 * - 글자 버튼: Fade(내용만 흐려짐)
 * - 아이콘 버튼: Highlight(원 안에 옅은 면)
 */

@Composable
fun LottoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = lottoButtonColors(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val press = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.pressFeedback(press, PressEffect.Shrink, shape),
        enabled = enabled,
        shape = shape,
        colors = colors,
        border = border,
        contentPadding = contentPadding,
        interactionSource = press,
        content = content,
    )
}

/**
 * 주 버튼 색. 누를 수 없을 때는 회색 대신 옅은 브랜드 색으로 흐린다.
 * Material 기본 비활성 색은 회색이라, 옆에 둔 회색 보조 버튼('자동')과 구분되지 않아 둘 다 꺼진 것처럼 보였다.
 */
@Composable
fun lottoButtonColors(): ButtonColors =
    ButtonDefaults.buttonColors(
        disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = DISABLED_PRIMARY_ALPHA),
        disabledContentColor = MaterialTheme.colorScheme.onPrimary,
    )

private const val DISABLED_PRIMARY_ALPHA = 0.3f

/**
 * 바탕·여백 없이 글자만 있는 버튼. "내 번호" 줄의 '지우기', 카드의 '다시 시도'처럼 내용 안의 작은 동작에 쓴다.
 *
 * Material TextButton은 안쪽 여백(12dp)과 높이가 있어, 줄 끝에 두면 글자가 화면 여백보다 안쪽에서 끝났다.
 * 글자 색을 직접 주면 꺼져도 흐려지지 않아 누를 수 없는 버튼이 켜진 것처럼 보였다. 여기서는 꺼지면 흐린다.
 * 누르는 영역은 Compose가 최소 터치 크기(48dp)까지 넓혀 준다.
 */
@Composable
fun LottoPlainTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
) {
    Text(
        modifier =
            modifier.pressable(
                onClick = onClick,
                effect = PressEffect.Fade,
                enabled = enabled,
                role = Role.Button,
            ),
        text = text,
        style = style,
        color = if (enabled) color else color.copy(alpha = DISABLED_TEXT_ALPHA),
    )
}

/** 꺼진 글자 버튼의 진하기. M3 비활성 기준값. */
private const val DISABLED_TEXT_ALPHA = 0.38f

/**
 * 큰 버튼의 옅은 회색 색. 두 버튼을 나란히 둘 때 왼쪽 보조 동작(취소, 자동)에 쓴다.
 * 주 동작은 기본 색(브랜드 초록)으로 두어 둘 중 무엇이 앞으로 가는 쪽인지 색으로 갈린다.
 */
@Composable
fun lottoWeakButtonColors(): ButtonColors =
    ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )

/**
 * 옅은 회색 보조 버튼. 큰 제목 오른쪽의 '편집'처럼 화면의 주 동작이 아닌 것에 쓴다.
 * 바탕에 살짝 어두운 면만 깔고 글자는 본문 보조색이라 주 버튼(초록)과 다투지 않는다.
 */
@Composable
fun LottoWeakButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
) {
    val shape = RoundedCornerShape(WeakButtonCorner)
    Box(
        modifier =
            modifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = WEAK_BUTTON_ALPHA))
                .pressable(onClick = onClick, effect = PressEffect.Shrink, shape = shape)
                .padding(horizontal = WeakButtonHorizontalPadding, vertical = WeakButtonVerticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WeakButtonIconGap),
        ) {
            icon?.let {
                Icon(
                    painter = it,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(WeakButtonIconSize),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** 보조 버튼 바탕의 진하기. 흰 카드 위든 회색 바탕 위든 면이 보일 만큼만 어둡게 한다. */
private const val WEAK_BUTTON_ALPHA = 0.06f
private val WeakButtonCorner = 10.dp
private val WeakButtonHorizontalPadding = 12.dp
private val WeakButtonVerticalPadding = 7.dp
private val WeakButtonIconSize = 16.dp
private val WeakButtonIconGap = 5.dp

@Composable
fun LottoTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    content: @Composable RowScope.() -> Unit,
) {
    val press = remember { MutableInteractionSource() }
    TextButton(
        onClick = onClick,
        modifier = modifier.pressFeedback(press, PressEffect.Fade, ButtonDefaults.textShape),
        enabled = enabled,
        colors = colors,
        interactionSource = press,
        content = content,
    )
}

@Composable
fun LottoIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    content: @Composable () -> Unit,
) {
    val press = remember { MutableInteractionSource() }
    IconButton(
        onClick = onClick,
        modifier = modifier.pressFeedback(press, PressEffect.Highlight, CircleShape),
        enabled = enabled,
        colors = colors,
        interactionSource = press,
        content = content,
    )
}

@Composable
fun LottoFilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    content: @Composable () -> Unit,
) {
    val press = remember { MutableInteractionSource() }
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.pressFeedback(press, PressEffect.Shrink, CircleShape),
        enabled = enabled,
        colors = colors,
        interactionSource = press,
        content = content,
    )
}

@Composable
fun LottoCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val press = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        modifier = modifier.pressFeedback(press, PressEffect.Shrink, shape),
        shape = shape,
        colors = colors,
        elevation = elevation,
        interactionSource = press,
        content = content,
    )
}
