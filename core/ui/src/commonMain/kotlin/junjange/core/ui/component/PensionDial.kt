package junjange.core.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import junjange.core.ui.resources.Res
import junjange.core.ui.resources.pension_dial_empty
import junjange.core.ui.resources.pension_dial_position
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** 숫자 한 줄 높이. 다이얼은 3줄(위·현재·아래)이 보인다. */
internal val DialRowHeight = 56.dp

/** 다이얼 한 칸 폭. */
internal val DialWidth = 46.dp

/** 가운데 줄의 공 지름과 띠 두께. */
private val CurrentRingSize = 40.dp
private val CurrentRingWidth = 3.dp

/** 손을 떼고 가까운 숫자로 맞춰지는 시간. */
private const val SETTLE_MS = 180

/** 자동 회전이 멈춘 뒤 튕기는 시간과 높이. */
private const val BOUNCE_MS = 280
private const val BOUNCE_PX = -4f

/** 이보다 적게 움직이고 떼면 탭으로 본다. */
private val TapSlop = 6.dp

/** 가운데에서 한 줄 떨어진 숫자의 진하기. */
private const val DIM_ALPHA = 0.3f

/** 자동 회전 때 최소 몇 바퀴 도는지. */
private const val ROLL_MIN_TURNS = 2

private const val DIGITS = 10

/** 위아래로 한 줄씩 늘 보이게, 그릴 숫자 줄 범위(바퀴 위치 기준). */
private val DrawnRows = -2..12

/** 감속(ease-out cubic). */
private val EaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

/** 살짝 넘쳤다 돌아오는 감속(ease-out back, s=2). */
private val EaseOutBack: Easing =
    Easing { t ->
        val u = 1 - t
        1 - u * u * (3 * u - 2)
    }

private fun mod10(n: Int): Int = ((n % DIGITS) + DIGITS) % DIGITS

private fun mod10(n: Float): Float = ((n % DIGITS) + DIGITS) % DIGITS

/**
 * 자동으로 뽑을 때 다이얼 하나가 도는 방법.
 *
 * @param key 바뀔 때마다 한 번 돈다.
 * @param target 멈출 숫자.
 * @param stopAfterMs 돌기 시작해서 멈출 때까지.
 */
internal data class DialRoll(
    val key: Long,
    val target: Int,
    val stopAfterMs: Int,
)

/**
 * 연금복권 한 자리를 고르는 금고 다이얼.
 *
 * - 위아래로 끌면 반 칸 넘을 때마다 한 칸 움직이고, 손을 떼면 가까운 숫자로 맞춰진다. 0과 9는 이어진다.
 * - 탭하면 누른 칸의 숫자로 맞춘다. 위 칸은 −1, 가운데·아래 칸은 +1. 비어 있을 때 가운데를 누르면 0.
 * - 화면 낭독기는 조절 가능한 값으로 읽고, 위아래로 쓸어 ±1 한다.
 *
 * 위치는 줄 단위로 끝없이 늘어나도 되고 그릴 때만 10으로 나눈 나머지를 쓴다. 그래서 자동 회전이
 * 여러 바퀴를 감속 애니메이션 한 번으로 돈다.
 *
 * @param value 고른 숫자. 아직 고르지 않았으면 null(가운데도 흐린 숫자와 점선 공).
 * @param ringColor 가운데 공의 띠 색(자리 색).
 */
@Composable
internal fun PensionDial(
    index: Int,
    value: Int?,
    onChange: (Int) -> Unit,
    enabled: Boolean,
    roll: DialRoll?,
    ringColor: Color,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val rowPx = with(density) { DialRowHeight.toPx() }
    val tapSlopPx = with(density) { TapSlop.toPx() }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val position = remember { Animatable((value ?: 0).toFloat()) }
    val bounce = remember { Animatable(0f) }
    // 이 다이얼이 마지막으로 알린 값. 부모 값이 바뀐 것이 내 조작의 결과인지 가른다.
    val lastEmitted = remember { IntArray(1) { value ?: -1 } }
    val rolling = remember { BooleanArray(1) }

    val currentValue by rememberUpdatedState(value)
    val currentOnChange by rememberUpdatedState(onChange)
    val currentEnabled by rememberUpdatedState(enabled)

    fun emit(next: Int) {
        lastEmitted[0] = next
        currentOnChange(next)
    }

    fun settleTo(target: Int) {
        scope.launch {
            position.animateTo(target.toFloat(), tween(SETTLE_MS, easing = EaseOutCubic))
            position.snapTo(mod10(target).toFloat())
        }
    }

    fun stepFrom(
        current: Int?,
        delta: Int,
    ) {
        if (current == null) {
            emit(0)
            scope.launch { position.snapTo(0f) }
            return
        }
        val target = position.value.roundToInt() + delta
        emit(mod10(target))
        settleTo(target)
    }

    // 자동 회전: 여러 바퀴 돌다가 target에 멈추고 살짝 튕긴다.
    LaunchedEffect(roll?.key) {
        val spin = roll ?: return@LaunchedEffect
        rolling[0] = true
        try {
            position.stop()
            val start = position.value
            val distance = ROLL_MIN_TURNS * DIGITS + mod10(spin.target - mod10(start).roundToInt())
            position.animateTo(start + distance, tween(spin.stopAfterMs, easing = EaseOutCubic))
            position.snapTo(spin.target.toFloat())
            lastEmitted[0] = spin.target
            haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
            bounce.snapTo(BOUNCE_PX)
            bounce.animateTo(0f, tween(BOUNCE_MS, easing = EaseOutBack))
        } finally {
            rolling[0] = false
        }
    }

    // 부모가 값을 바꾼 경우(지우기 등)만 위치를 맞춘다. 지우면 0으로 굴러 돌아간다.
    LaunchedEffect(value) {
        if (rolling[0] || (value ?: -1) == lastEmitted[0]) return@LaunchedEffect
        lastEmitted[0] = value ?: -1
        if (value == null) {
            val now = position.value.roundToInt()
            position.animateTo((now + mod10(-now)).toFloat(), tween(SETTLE_MS, easing = EaseOutCubic))
            position.snapTo(0f)
        } else {
            position.snapTo(value.toFloat())
        }
    }

    val empty = value == null
    val digitColor = if (empty) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.onSurface
    val emptyRingColor = MaterialTheme.colorScheme.outline
    val label = stringResource(Res.string.pension_dial_position, index + 1)
    val emptyLabel = stringResource(Res.string.pension_dial_empty)

    Box(
        modifier =
            modifier
                .size(width = DialWidth, height = DialRowHeight * 3)
                .clip(RoundedCornerShape(DialWidth / 2))
                // 흰 화면 위의 옅은 회색 칸. 가운데 공은 흰 면이라 칸 안에서 떠 보인다.
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .semantics {
                    contentDescription = label
                    stateDescription = value?.toString() ?: emptyLabel
                    progressBarRangeInfo = ProgressBarRangeInfo((value ?: 0).toFloat(), 0f..9f, steps = 8)
                    if (enabled) {
                        setProgress { target ->
                            val next = mod10(target.roundToInt())
                            emit(next)
                            scope.launch { position.snapTo(next.toFloat()) }
                            true
                        }
                    }
                }.pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        if (!currentEnabled || rolling[0]) return@awaitEachGesture
                        down.consume()
                        val start = position.value.roundToInt()
                        var lastDigit = mod10(start)
                        var moved = false
                        var dy = 0f
                        scope.launch { position.snapTo(start.toFloat()) }
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            dy = change.position.y - down.position.y
                            change.consume()
                            if (!change.pressed) break
                            if (!moved && abs(dy) < tapSlopPx) continue
                            moved = true
                            // 위로 끌면(dy<0) 다음 숫자가 올라온다. 끄는 동안은 부모에 알리지 않고 뗄 때 한 번 알린다.
                            val next = start - dy / rowPx
                            scope.launch { position.snapTo(next) }
                            val digit = mod10(next.roundToInt())
                            if (digit != lastDigit) {
                                lastDigit = digit
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                            }
                        }
                        if (moved) {
                            val target = (start - dy / rowPx).roundToInt()
                            emit(mod10(target))
                            settleTo(target)
                        } else {
                            haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            // 누른 칸으로 맞춘다: 위 칸(이전 숫자)은 −1, 아래 칸·가운데는 +1.
                            val y = down.position.y
                            val row =
                                if (y < rowPx) {
                                    -1
                                } else if (y >= rowPx * 2) {
                                    1
                                } else {
                                    0
                                }
                            if (currentValue == null && row != 0) {
                                val target = start + row
                                emit(mod10(target))
                                settleTo(target)
                            } else {
                                stepFrom(currentValue, if (row == -1) -1 else 1)
                            }
                        }
                    }
                },
    ) {
        // 가운데 줄의 공(자리 색 띠). 비어 있으면 점선.
        Box(
            modifier =
                Modifier
                    .align(Alignment.Center)
                    .size(CurrentRingSize)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape)
                    .then(
                        if (empty) {
                            Modifier.dashedCircle(emptyRingColor, CurrentRingWidth)
                        } else {
                            Modifier.border(CurrentRingWidth, pensionRingColor(ringColor), CircleShape)
                        },
                    ),
        )
        Box(modifier = Modifier.graphicsLayer { translationY = bounce.value }) {
            val wheel = mod10(position.value)
            for (i in DrawnRows) {
                val y = rowPx + (i - wheel) * rowPx
                val alpha = 1f - (1f - DIM_ALPHA) * min(1f, abs(wheel - i))
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(DialRowHeight)
                            .offset { IntOffset(0, y.roundToInt()) }
                            .graphicsLayer { this.alpha = alpha },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = mod10(i).toString(),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                        color = digitColor,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** 원 테두리를 점선으로 그린다. 아직 비어 있는 자리 표시. */
internal fun Modifier.dashedCircle(
    color: Color,
    width: Dp,
): Modifier =
    drawBehind {
        val stroke = width.toPx()
        drawCircle(
            color = color,
            radius = (size.minDimension - stroke) / 2,
            center = Offset(size.width / 2, size.height / 2),
            style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(stroke * 1.6f, stroke * 1.4f))),
        )
    }
