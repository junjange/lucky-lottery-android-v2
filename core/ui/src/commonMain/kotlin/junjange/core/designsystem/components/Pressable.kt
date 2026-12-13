package junjange.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.Modifier
import androidx.compose.ui.Modifier.Node
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * 누름 효과. 두 OS에서 같고, Material 리플을 쓰지 않는다(템플릿 docs/DESIGN.md 3장 '누름 효과').
 * 리플은 요소의 모양을 몰라서 둥근 버튼에도 네모로 퍼지고, iOS에서는 낯선 Android 동작이다.
 * 효과는 늘 주어진 [Shape] 안에서만 그린다.
 *
 * 구현은 compose-multiplatform-template의 `core/designsystem/component/Pressable.kt`를 옮겼다.
 * 그 서비스는 어두운 화면 하나라 Highlight를 흰색으로 칠하지만, 이 앱은 밝은/어두운 테마가 있어
 * 그 자리의 글자색(LocalContentColor)으로 옅게 칠한다.
 */
enum class PressEffect {
    /** 버튼, 칩, 카드: 살짝(3%) 작아지며 모양 안이 어두워진다. */
    Shrink,

    /** 큰 터치 영역 안의 작은 버튼/칩: 작아지기만 한다. 칩 밖으로 아무것도 그리지 않는다. */
    ShrinkOnly,

    /** 목록 줄, 아이콘 버튼: 모양 안에 옅은 면. 움직이지 않는다. */
    Highlight,

    /** 글자 버튼, 큰 터치 영역 안의 작은 표시: 내용만 흐려진다. */
    Fade,
}

/** 목록 줄의 Highlight 모양. */
val RowPressShape = RoundedCornerShape(12.dp)

/**
 * 앱 기본 누름 효과(LottoTheme의 LocalIndication). 내용만 흐려지고 상자를 그리지 않아서,
 * 효과를 고르지 않은 clickable도 어색하지 않다.
 */
val DefaultPressIndication: IndicationNodeFactory = PressIndication(PressEffect.Fade, RowPressShape)

/**
 * 리플 대신 앱의 누름 효과를 쓰는 [clickable]. 터치 크기를 정하는 modifier 뒤, 모양을 그리는 것(clip, background)
 * 앞에 둔다. 그래야 Shrink가 배경까지 함께 줄이고, Highlight가 터치 영역을 [shape]대로 채운다.
 */
fun Modifier.pressable(
    onClick: () -> Unit,
    effect: PressEffect = PressEffect.Highlight,
    shape: Shape = RowPressShape,
    enabled: Boolean = true,
    role: Role? = Role.Button,
    onClickLabel: String? = null,
    interactionSource: MutableInteractionSource? = null,
): Modifier =
    clickable(
        interactionSource = interactionSource,
        indication = PressIndication(effect, shape),
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role,
        onClick = onClick,
    )

/** 둥근 아이콘 버튼용 [pressable]: Highlight가 원이다. */
fun Modifier.pressableIcon(
    onClick: () -> Unit,
    enabled: Boolean = true,
    onClickLabel: String? = null,
): Modifier = pressable(onClick, PressEffect.Highlight, CircleShape, enabled, Role.Button, onClickLabel)

/**
 * Material 부품(Button, FAB, Card 등)에 누름 효과를 단다. 그 부품의 `interactionSource`에 같은 [source]를 넘긴다.
 * LottoTheme이 리플을 꺼 두므로(LocalRippleConfiguration = null), 이걸 달지 않은 Material 부품은 누름 표시가 없다.
 *
 * ```
 * val press = remember { MutableInteractionSource() }
 * Button(onClick, Modifier.pressFeedback(press, PressEffect.Shrink, shape), interactionSource = press)
 * ```
 */
fun Modifier.pressFeedback(
    source: InteractionSource,
    effect: PressEffect,
    shape: Shape,
): Modifier = indication(source, PressIndication(effect, shape))

private data class PressIndication(
    val effect: PressEffect,
    val shape: Shape,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = PressNode(interactionSource, effect, shape)
}

private class PressNode(
    private val interactions: InteractionSource,
    private val effect: PressEffect,
    private val shape: Shape,
) : Node(),
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {
    private val pressed = Animatable(0f)

    override fun onAttach() {
        coroutineScope.launch {
            interactions.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        launch { pressed.animateTo(1f, tween(PRESS_IN_MS)) }
                    }

                    is PressInteraction.Release, is PressInteraction.Cancel -> {
                        launch {
                            // 아주 짧게 눌러도 효과가 보였다가 사라진다.
                            if (pressed.isRunning) pressed.animateTo(1f, tween(PRESS_IN_MS))
                            pressed.animateTo(0f, tween(PRESS_OUT_MS))
                        }
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        val p = pressed.value
        when (effect) {
            PressEffect.Shrink -> {
                scale(1f - SHRINK * p) {
                    this@draw.drawContent()
                    if (p > 0f) drawOutline(shape.createOutline(size, layoutDirection, this), Color.Black, alpha = DARKEN * p)
                }
            }

            PressEffect.ShrinkOnly -> {
                scale(1f - SHRINK * p) { this@draw.drawContent() }
            }

            PressEffect.Highlight -> {
                if (p > 0f) {
                    val tint = currentValueOf(LocalContentColor)
                    drawOutline(shape.createOutline(size, layoutDirection, this), tint, alpha = HIGHLIGHT * p)
                }
                drawContent()
            }

            PressEffect.Fade -> {
                if (p == 0f) {
                    drawContent()
                } else {
                    val canvas = drawContext.canvas
                    canvas.saveLayer(Rect(Offset.Zero, size), Paint().apply { alpha = 1f - FADE * p })
                    drawContent()
                    canvas.restore()
                }
            }
        }
    }

    private companion object {
        const val PRESS_IN_MS = 90
        const val PRESS_OUT_MS = 220
        const val SHRINK = 0.03f
        const val DARKEN = 0.14f
        const val HIGHLIGHT = 0.08f
        const val FADE = 0.5f
    }
}
