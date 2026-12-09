package junjange.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape

/*
 * Material 부품에 앱의 누름 효과(Pressable.kt)를 단 것. 모양과 색은 Material 그대로이고, 누를 때
 * 리플 대신 템플릿 docs/DESIGN.md 3장의 효과를 쓴다. 화면 코드는 Material 이름 앞에 Lotto만 붙여 쓴다.
 *
 * - 버튼, FAB, 카드: Shrink(3% 작아지며 어두워짐)
 * - 글자 버튼: Fade(내용만 흐려짐)
 * - 아이콘 버튼: Highlight(원 안에 옅은 면)
 */

@Composable
fun LottoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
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
fun LottoFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = FloatingActionButtonDefaults.shape,
    content: @Composable () -> Unit,
) {
    val press = remember { MutableInteractionSource() }
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier.pressFeedback(press, PressEffect.Shrink, shape),
        shape = shape,
        interactionSource = press,
        content = content,
    )
}

@Composable
fun LottoExtendedFloatingActionButton(
    text: @Composable () -> Unit,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    shape: Shape = FloatingActionButtonDefaults.extendedFabShape,
) {
    val press = remember { MutableInteractionSource() }
    ExtendedFloatingActionButton(
        text = text,
        icon = icon,
        onClick = onClick,
        modifier = modifier.pressFeedback(press, PressEffect.Shrink, shape),
        expanded = expanded,
        shape = shape,
        interactionSource = press,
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
