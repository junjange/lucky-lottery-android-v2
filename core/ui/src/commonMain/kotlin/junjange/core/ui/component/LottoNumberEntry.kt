package junjange.core.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import junjange.core.designsystem.components.LottoIconButton
import junjange.core.designsystem.theme.LottoSpacing
import junjange.core.designsystem.theme.keepWords
import junjange.core.designsystem.theme.toLotteryColor
import junjange.core.domain.model.LottoType
import junjange.core.ui.resources.Res
import junjange.core.ui.resources.add_number
import junjange.core.ui.resources.enter_lotto_numbers
import junjange.core.ui.resources.lotto_entry_games_count
import junjange.core.ui.resources.lotto_entry_max_games
import junjange.core.ui.resources.lotto_entry_remove_game
import junjange.core.ui.resources.save_title
import org.jetbrains.compose.resources.stringResource

/** 로또 번호의 최댓값(1~45). */
private const val LOTTO_MAX_NUMBER = 45

/** 한 게임에 담기는 번호 개수. */
private const val NUMBERS_PER_GAME = 6

/**
 * 담을 수 있는 게임 수.
 *
 * 실물 용지는 A~E 다섯 게임이지만 여러 장을 이어서 담을 수 있어야 해서 더 열어 둔다.
 * 상한은 게임 이름이 알파벳을 벗어나지 않는 26(A~Z)에서 잡는다.
 */
private const val MAX_GAMES = 26

/** 번호판 한 줄의 칸 수. 45개가 일곱 줄 여섯 칸에 차고 마지막 줄에 세 개가 가운데로 남는다. */
private const val GRID_COLUMNS = 6

/** 고른 자리·번호판의 볼 지름. */
private val PickBallSize = 40.dp

/** 고른 자리 하나의 칸. 커서 링(볼 + 8)이 들어가는 크기다. 칸 사이 2를 더해 볼 중심이 50씩 떨어진다. */
private val SlotSize = PickBallSize + 8.dp
private val SlotGap = 2.dp

/**
 * 번호판 칸 폭과 간격. 360dp 기준 폭: 48×6 + 6×5 = 318dp ≤ 화면 안쪽 320dp.
 * 줄 사이는 12로, 볼(40)과 합쳐 한 줄이 52dp를 차지한다.
 */
private val GridCellWidth = 48.dp
private val GridGap = 6.dp
private val GridRowGap = 12.dp

/** 누르는 동안의 투명도. */
private const val PRESSED_ALPHA = 0.7f

/** 고른 볼이 튀어 오르기 시작하는 크기와 스프링(통통 튀게). */
private const val POP_FROM_SCALE = 0.5f
private val PopSpring = spring<Float>(dampingRatio = 0.33f, stiffness = 724f)

/**
 * 로또 번호 직접 담기.
 *
 * 1~45 격자에서 골라 담는다. 예전에는 여섯 칸에 숫자를 타이핑하는 방식이었는데, 그 방식은
 * 두 자리 수 때문에 문제가 겹쳐 있었다. 1~4를 넣으면 10~45가 될 수 있어 그 칸에 머물고
 * 5~9를 넣으면 바로 다음 칸으로 넘어가서, 같은 동작인데 숫자에 따라 결과가 달랐다.
 * 게다가 iOS 숫자 키패드에는 리턴 키가 없어(`KeyboardType.Number` → `UIKeyboardTypeNumberPad`)
 * 다음 칸으로 넘길 방법도, 키보드를 내릴 방법도 없었다.
 *
 * 골라 담는 방식은 그 원인을 없앤다. 키보드가 뜨지 않고, 없는 번호를 고를 수 없어 범위 검증이
 * 필요 없고, 한 게임 안에서 같은 번호를 두 번 가질 수 없어 중복 검증도 필요 없다.
 * 그래서 예전에 있던 `onDuplicateLottery` 콜백이 사라졌다.
 */
@Composable
fun LottoNumberEntry(
    onClose: () -> Unit,
    onSubmit: (List<List<String>>) -> Unit,
) {
    // 담기를 마친 게임들. 고른 순서가 아니라 오름차순으로 보관해 목록·저장 형태를 맞춘다.
    val games = rememberSaveableStateList<List<Int>>()

    // 지금 고르고 있는 게임. 커서로 자리를 고쳐야 하므로 자리 수를 고정하고 빈 자리는 null로 둔다.
    val picks = rememberSaveableStateList<Int?>(null, null, null, null, null, null)

    // 다음 번호가 들어갈 자리.
    var activeIndex by rememberSaveable { mutableIntStateOf(0) }

    val haptics = LocalHapticFeedback.current

    val filledCount = picks.count { it != null }
    val isPickingComplete = filledCount == NUMBERS_PER_GAME
    val completeGameCount = games.size + if (isPickingComplete) 1 else 0
    // 이미 담은 게임이 상한이면 새 게임을 고를 수 없다. 지금 고르는 게임은 세지 않는다. 예전에는 마지막 게임을
    // 다 고르는 순간 잠겨 그 게임을 고칠 수 없었다.
    val isFull = games.size >= MAX_GAMES

    fun resetPicking() {
        picks.indices.forEach { picks[it] = null }
        activeIndex = 0
    }

    // 새 번호 6개를 작은 수부터 채운다. 골라 둔 번호도 새 번호로 바뀐다.
    fun pickAuto() {
        (1..LOTTO_MAX_NUMBER)
            .shuffled()
            .take(NUMBERS_PER_GAME)
            .sorted()
            .forEachIndexed { i, n -> picks[i] = n }
        activeIndex = NUMBERS_PER_GAME - 1
        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
    }

    // 커서 자리에 넣고 커서는 다음 칸으로(마지막 칸에서 멈춘다). 커서 자리의 번호를 다시 누르면 빠진다.
    // 다른 자리에 이미 있는 번호는 누르지 않은 것으로 본다.
    fun pickNumber(number: Int) {
        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
        if (picks[activeIndex] == number) {
            picks[activeIndex] = null
            return
        }
        if (number in picks) return
        picks[activeIndex] = number
        activeIndex = minOf(activeIndex + 1, NUMBERS_PER_GAME - 1)
    }

    fun currentGame(): List<Int> = picks.filterNotNull().sorted()

    NumberEntryScaffold(
        title = stringResource(Res.string.enter_lotto_numbers),
        addLabel = stringResource(Res.string.add_number),
        addEnabled = isPickingComplete && !isFull,
        confirmLabel = stringResource(Res.string.save_title),
        confirmEnabled = completeGameCount > 0,
        // 담아 둔 게임뿐 아니라 고르는 중인 번호도 저장 전이므로 함께 센다.
        hasUnsaved = games.isNotEmpty() || filledCount > 0,
        onClose = onClose,
        onAdd = {
            games.add(currentGame())
            resetPicking()
        },
        // 담기를 누르지 않고 바로 저장해도 지금 고른 게임을 함께 저장한다.
        onConfirm = {
            val result = games + if (isPickingComplete) listOf(currentGame()) else emptyList()
            onSubmit(result.map { numbers -> numbers.map { it.toString() } })
        },
    ) {
        Spacer(modifier = Modifier.height(LottoSpacing.base))

        if (isFull) {
            EntryGuide(text = stringResource(Res.string.lotto_entry_max_games))
            Spacer(modifier = Modifier.height(LottoSpacing.base))
        }

        if (games.isNotEmpty()) {
            EntrySectionLabel(text = stringResource(Res.string.lotto_entry_games_count, games.size))

            games.forEachIndexed { index, numbers ->
                CommittedGameRow(
                    label = gameLabel(index),
                    onRemove = { games.removeAt(index) },
                ) {
                    numbers.forEach { number ->
                        LottoBall(
                            lottoType = LottoType.LOTTO645,
                            lottoColor = number.toLotteryColor(),
                            lottoTitle = number.toString(),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(LottoSpacing.xl))
        }

        MyNumberHeader(
            onReset = {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                resetPicking()
            },
            onAuto = ::pickAuto,
            resetEnabled = filledCount > 0,
            autoEnabled = !isFull,
        )

        Spacer(modifier = Modifier.height(LottoSpacing.xl))

        PickedSlots(
            picks = picks,
            activeIndex = activeIndex,
            onSlotClick = { index ->
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                activeIndex = index
            },
        )

        Spacer(modifier = Modifier.height(LottoSpacing.xxl))

        NumberGrid(picks = picks, enabled = !isFull, onNumberClick = ::pickNumber)

        Spacer(modifier = Modifier.height(LottoSpacing.base))
    }
}

/** 게임 이름. 실물 용지의 A~E와 같은 방식으로 붙이고, 다섯 게임을 넘으면 F부터 이어 간다. */
internal fun gameLabel(index: Int): String = ('A' + index).toString()

/** 섹션 라벨. 라벨과 그 내용은 4dp로 붙여 한 덩어리로 읽히게 한다. */
@Composable
internal fun EntrySectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(LottoSpacing.xs))
}

/**
 * 담기를 마친 게임 한 줄.
 *
 * 360dp 기준 폭: 라벨 24 + 간격 8 + (볼 30×6 + 간격 8×5) + 간격 8 + 지우기 48 = 308dp ≤ 320dp.
 * 연금복권은 라벨 대신 40dp 조 칩이 들어가지만 볼이 26dp라 300dp로 더 여유가 있다.
 */
@Composable
internal fun CommittedGameRow(
    label: String,
    onRemove: () -> Unit,
    leading: @Composable (() -> Unit)? = null,
    balls: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LottoSpacing.sm),
    ) {
        if (leading != null) {
            leading()
        } else {
            Text(
                modifier = Modifier.size(24.dp),
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(LottoSpacing.sm)) {
            balls()
        }

        Spacer(modifier = Modifier.weight(1f))

        LottoIconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(Res.string.lotto_entry_remove_game, label),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * 사용법 안내.
 *
 * 예전에는 "3개 더 고르면 담을 수 있어요"처럼 남은 개수를 셌다. 그 문구는 번호를 누를 때마다
 * 바뀌어서 계속 읽어야 할 정보처럼 보이는데, 정작 무엇을 어떻게 눌러야 하는지는 알려주지 않았다.
 * 남은 개수는 위 여섯 자리의 빈 칸을 보면 이미 알 수 있다.
 *
 * 이 앱은 이용자 연령이 높은 편이라 고정된 설명을 한 번 읽으면 되는 편이 낫다.
 * 그래서 문구를 바꾸지 않고, 본문 글자 크기(`bodyMedium`)로 키운다.
 *
 * 높이를 고정하지 않는다. 글씨를 키워 쓰는 이용자에게 두 줄이 잘리면 안 되고,
 * 문구가 바뀌지 않으니 높이를 못 박아 흔들림을 막을 이유도 없다.
 */
@Composable
internal fun EntryGuide(text: String) {
    Text(
        modifier = Modifier.fillMaxWidth(),
        text = text.keepWords(),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * 지금 고르는 여섯 자리. 커서 자리는 강조색 링(번호가 있으면 볼 바깥, 비어 있으면 그 자리 테두리)으로 표시하고,
 * 빈 자리는 점선 원이다. 자리를 누르면 커서만 옮겨온다. 번호가 바뀐 자리의 볼은 튀어 오른다.
 */
@Composable
private fun PickedSlots(
    picks: List<Int?>,
    activeIndex: Int,
    onSlotClick: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SlotGap, Alignment.CenterHorizontally),
    ) {
        picks.forEachIndexed { index, number ->
            val isActive = index == activeIndex
            val press = remember { MutableInteractionSource() }
            val pressed by press.collectIsPressedAsState()
            Box(
                modifier =
                    Modifier
                        .size(SlotSize)
                        .graphicsLayer { alpha = if (pressed) PRESSED_ALPHA else 1f }
                        .selectable(
                            selected = isActive,
                            interactionSource = press,
                            indication = null,
                            role = Role.RadioButton,
                            onClick = { onSlotClick(index) },
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (number != null) {
                    // 번호가 바뀌면 새 볼로 그려서 튀어 오르게 한다.
                    key(number) { PickBall(number = number, selected = true, popOnAppear = true) }
                    if (isActive) {
                        Box(
                            modifier =
                                Modifier
                                    .size(SlotSize)
                                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        )
                    }
                } else {
                    Box(
                        modifier =
                            Modifier
                                .size(PickBallSize)
                                .then(
                                    if (isActive) {
                                        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    } else {
                                        Modifier.dashedCircle(MaterialTheme.colorScheme.outlineVariant, 2.dp)
                                    },
                                ),
                    )
                }
            }
        }
    }
}

/** 1~45 번호판. 여섯 칸씩 일곱 줄, 마지막 세 개는 가운데로 모은다. */
@Composable
private fun NumberGrid(
    picks: List<Int?>,
    enabled: Boolean,
    onNumberClick: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(GridRowGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        for (row in (1..LOTTO_MAX_NUMBER).chunked(GRID_COLUMNS)) {
            Row(horizontalArrangement = Arrangement.spacedBy(GridGap)) {
                row.forEach { number ->
                    Box(modifier = Modifier.width(GridCellWidth), contentAlignment = Alignment.Center) {
                        PickBall(
                            number = number,
                            selected = number in picks,
                            popOnAppear = false,
                            onClick = if (enabled) ({ onNumberClick(number) }) else null,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 고르는 화면의 로또 볼. 고르면 번호 색으로 채우고 흰 글자, 아니면 옅은 회색 면에 테두리와 회색 글자.
 * 골라지는 순간 0.5배에서 1배로 튀어 오른다. 누르는 동안은 흐려진다.
 *
 * @param popOnAppear 처음 그려질 때 이미 골라져 있으면 튈지. 고른 자리에 새로 들어온 볼은 true.
 */
@Composable
private fun PickBall(
    number: Int,
    selected: Boolean,
    popOnAppear: Boolean,
    onClick: (() -> Unit)? = null,
) {
    val scale = remember { Animatable(if (popOnAppear && selected) POP_FROM_SCALE else 1f) }
    // 마지막으로 반영한 상태. 바뀔 때만 튄다.
    var lastSelected by remember { mutableStateOf(if (popOnAppear && selected) null else selected) }
    LaunchedEffect(selected) {
        if (lastSelected == selected) return@LaunchedEffect
        lastSelected = selected
        if (selected) {
            scale.snapTo(POP_FROM_SCALE)
            scale.animateTo(1f, PopSpring)
        } else {
            scale.animateTo(1f)
        }
    }
    val press = remember { MutableInteractionSource() }
    val pressed by press.collectIsPressedAsState()
    val ballColor = number.toLotteryColor()
    Box(
        modifier =
            Modifier
                .size(PickBallSize)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    alpha = if (pressed) PRESSED_ALPHA else 1f
                }.clip(CircleShape)
                .background(if (selected) ballColor else MaterialTheme.colorScheme.surfaceContainer)
                .then(if (selected) Modifier else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape))
                .then(
                    if (onClick != null) {
                        Modifier.toggleable(
                            value = selected,
                            interactionSource = press,
                            indication = null,
                            role = Role.Checkbox,
                            onValueChange = { onClick() },
                        )
                    } else {
                        Modifier
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
