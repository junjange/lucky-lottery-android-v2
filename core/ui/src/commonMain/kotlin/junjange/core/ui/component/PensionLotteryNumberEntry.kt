package junjange.core.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import junjange.core.designsystem.components.LottoTextButton
import junjange.core.designsystem.theme.LottoSpacing
import junjange.core.designsystem.theme.lotteryColors
import junjange.core.domain.model.LottoType
import junjange.core.ui.resources.Res
import junjange.core.ui.resources.add_number
import junjange.core.ui.resources.enter_pension_lottery_number
import junjange.core.ui.resources.group_title
import junjange.core.ui.resources.lotto_entry_games_count
import junjange.core.ui.resources.lotto_entry_max_games
import junjange.core.ui.resources.pension_auto
import junjange.core.ui.resources.pension_dial_hint
import junjange.core.ui.resources.pension_my_number
import junjange.core.ui.resources.pension_reset
import junjange.core.ui.resources.save_title
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.random.Random

/** 조를 뺀 번호 자리 수. */
private const val DIGITS_PER_GAME = 6

/** 조는 1조부터 5조까지만 발행된다. */
private const val GROUP_COUNT = 5

/**
 * 담은 게임 줄의 볼 크기.
 *
 * 로또(30dp)보다 작다. 한 자리 숫자만 담는 데다 앞에 조 칩까지 붙어서, 같은 크기로 두면
 * 볼 사이 간격을 로또 줄만큼 벌릴 수 없다.
 */
private val CommittedBallSize = 26.dp

/** 로또와 같은 상한. 게임 이름이 알파벳을 벗어나지 않는 26(A~Z)까지 담는다. */
private const val MAX_GAMES = 26

/** 미리보기 볼 지름과 띠 두께. */
private val PreviewBallSize = 36.dp
private val PreviewRingWidth = 2.dp

/** 다이얼 사이 간격. 360dp 기준 폭: 46×6 + 8×5 = 316dp ≤ 화면 안쪽 320dp. */
private val DialGap = 8.dp
private val DialsWidth = DialWidth * DIGITS_PER_GAME + DialGap * (DIGITS_PER_GAME - 1)

/** 6칸을 가로지르는 선택 창이 다이얼 바깥으로 나오는 폭. */
private val SelectionWindowOverhang = 4.dp

/** 조 칩 높이. */
private val BandChipHeight = 44.dp

// 자동으로 뽑기 타이밍. 조 칩이 돌다 멈추고, 다이얼은 왼쪽부터 차례로 멈춘다.
private const val BAND_CYCLE_MS = 90L
private const val BAND_STOP_MS = 420L
private const val DIAL_FIRST_STOP_MS = BAND_STOP_MS + 140
private const val DIAL_STOP_GAP_MS = 140L
private const val AUTO_TOTAL_MS = DIAL_FIRST_STOP_MS + DIAL_STOP_GAP_MS * (DIGITS_PER_GAME - 1)

/** 조 칩 색이 바뀌는 시간. */
private const val CHIP_TRANSITION_MS = 180

/**
 * 연금복권 번호 직접 담기.
 *
 * '그냥복권' 앱의 연금 번호 고르기와 같은 구성이다. "내 번호" 줄(지우기 · 자동으로 뽑기) 아래 조와
 * 여섯 자리 미리보기, 조 칩 5개, 여섯 자리 금고 다이얼([PensionDial])을 둔다.
 *
 * 예전에는 조 세그먼트 + 0~9 키패드로, 자리를 골라 숫자를 하나씩 눌러 넣었다. 다이얼은 자리마다
 * 위아래로 굴려 바로 고르고, 지금 고른 번호 전체가 한눈에 보인다.
 *
 * 그냥복권은 번호 하나를 내고 끝나지만 이 앱은 용지의 여러 게임을 담아야 해서, 하단 '번호 추가'로
 * 게임을 쌓고 상단 '저장'으로 한 번에 저장하는 흐름은 그대로 둔다.
 */
@Composable
fun PensionLotteryNumberEntry(
    onClose: () -> Unit,
    onSubmit: (List<List<String>>) -> Unit,
) {
    // 담기를 마친 게임들. 각 항목은 [조, 여섯 자리] 순서로, 저장 형식과 같게 보관한다.
    val games = remember { mutableStateListOf<List<Int>>() }

    var group by remember { mutableStateOf<Int?>(null) }
    val digits = remember { mutableStateListOf<Int?>(null, null, null, null, null, null) }
    val rolls = remember { mutableStateListOf<DialRoll?>(null, null, null, null, null, null) }
    var isRolling by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val tapFeedback = rememberNumberTapFeedback()

    val isPickingComplete = group != null && digits.all { it != null }
    val completeGameCount = games.size + if (isPickingComplete) 1 else 0
    val isFull = completeGameCount >= MAX_GAMES
    val inputLocked = isRolling || isFull

    fun currentGame(): List<Int> = listOf(group!!) + digits.map { it!! }

    fun reset() {
        group = null
        digits.indices.forEach { digits[it] = null }
    }

    // 새 번호 전체를 뽑는다. 조 칩이 돌다 멈추고, 다이얼이 왼쪽부터 차례로 굴러 멈춘다.
    fun pickAuto() {
        if (inputLocked) return
        tapFeedback(false)
        val pickedGroup = Random.nextInt(1, GROUP_COUNT + 1)
        val pickedDigits = List(DIGITS_PER_GAME) { Random.nextInt(0, 10) }
        val key = Random.nextLong()
        isRolling = true
        digits.indices.forEach { digits[it] = null }
        pickedDigits.forEachIndexed { i, target ->
            rolls[i] = DialRoll(key = key, target = target, stopAfterMs = (DIAL_FIRST_STOP_MS + DIAL_STOP_GAP_MS * i).toInt())
        }
        scope.launch {
            val cycle =
                launch {
                    while (true) {
                        delay(BAND_CYCLE_MS)
                        group = (group ?: 0) % GROUP_COUNT + 1
                    }
                }
            delay(BAND_STOP_MS)
            cycle.cancel()
            group = pickedGroup
        }
        pickedDigits.forEachIndexed { i, target ->
            scope.launch {
                delay(DIAL_FIRST_STOP_MS + DIAL_STOP_GAP_MS * i)
                digits[i] = target
            }
        }
        scope.launch {
            delay(AUTO_TOTAL_MS)
            isRolling = false
        }
    }

    NumberEntryScaffold(
        title = stringResource(Res.string.enter_pension_lottery_number),
        addLabel = stringResource(Res.string.add_number),
        addEnabled = isPickingComplete && !isFull && !isRolling,
        // '자동으로 뽑기'는 "내 번호" 줄로 올라가서 하단은 '번호 추가' 하나다.
        autoLabel = null,
        autoEnabled = false,
        confirmLabel = stringResource(Res.string.save_title),
        confirmEnabled = completeGameCount > 0 && !isRolling,
        // 담아 둔 게임뿐 아니라 고르는 중인 조·자리도 저장 전이므로 함께 센다.
        hasUnsaved = games.isNotEmpty() || group != null || digits.any { it != null },
        onClose = onClose,
        onAdd = {
            games.add(currentGame())
            reset()
        },
        onAuto = {},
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
                    // 칩 높이를 옆 볼과 같게 맞춘다.
                    leading = { LottoGroupChip(group = numbers.first().toString(), height = CommittedBallSize) },
                ) {
                    numbers.drop(1).forEachIndexed { digitIndex, digit ->
                        LottoBall(
                            lottoType = LottoType.LOTTO720,
                            lottoColor = lotteryColors[digitIndex + 1],
                            lottoTitle = digit.toString(),
                            size = CommittedBallSize,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(LottoSpacing.xl))
        }

        // "내 번호" + 지우기 · 자동으로 뽑기
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(Res.string.pension_my_number),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            LottoTextButton(onClick = { if (!inputLocked) reset() }, enabled = !isRolling) {
                Text(
                    text = stringResource(Res.string.pension_reset),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LottoTextButton(onClick = ::pickAuto, enabled = !inputLocked) {
                Text(
                    text = stringResource(Res.string.pension_auto),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Spacer(modifier = Modifier.height(LottoSpacing.base))

        PensionNumberPreview(group = group, digits = digits)

        Spacer(modifier = Modifier.height(LottoSpacing.xl))

        BandChips(
            value = group,
            onChange = { band ->
                group = band
                tapFeedback(false)
            },
            enabled = !inputLocked,
        )

        Spacer(modifier = Modifier.height(LottoSpacing.xl))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Box(modifier = Modifier.width(DialsWidth)) {
                Row(horizontalArrangement = Arrangement.spacedBy(DialGap)) {
                    repeat(DIGITS_PER_GAME) { i ->
                        PensionDial(
                            index = i,
                            value = digits[i],
                            onChange = { digits[i] = it },
                            enabled = !inputLocked,
                            roll = rolls[i],
                            ringColor = lotteryColors[i + 1],
                        )
                    }
                }
                // 6칸을 가로지르는 선택 창. 누름은 아래 다이얼이 받는다.
                Box(
                    modifier =
                        Modifier
                            .offset(x = -SelectionWindowOverhang, y = DialRowHeight)
                            .width(DialsWidth + SelectionWindowOverhang * 2)
                            .height(DialRowHeight)
                            .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                )
            }
        }

        Spacer(modifier = Modifier.height(LottoSpacing.base))

        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.pension_dial_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(LottoSpacing.base))
    }
}

/**
 * 지금 고르는 번호 "조 + 여섯 자리" 미리보기. 비어 있는 자리는 점선 원이다.
 * 화면 낭독기는 한 덩어리로 "3조 123456"처럼 읽는다.
 */
@Composable
private fun PensionNumberPreview(
    group: Int?,
    digits: List<Int?>,
) {
    val complete = group != null && digits.all { it != null }
    val label = if (complete) "${group}조 ${digits.joinToString("")}" else "조와 번호를 골라 주세요"
    Row(
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PreviewBall(label = group?.toString(), ringColor = MaterialTheme.colorScheme.outlineVariant)
        Text(
            modifier = Modifier.padding(start = 2.dp, end = LottoSpacing.xs),
            text = stringResource(Res.string.group_title),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            digits.forEachIndexed { i, digit ->
                PreviewBall(label = digit?.toString(), ringColor = lotteryColors[i + 1])
            }
        }
    }
}

@Composable
private fun PreviewBall(
    label: String?,
    ringColor: Color,
) {
    Box(
        modifier =
            Modifier
                .size(PreviewBallSize)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape)
                .then(
                    if (label == null) {
                        Modifier.dashedCircle(MaterialTheme.colorScheme.outline, PreviewRingWidth)
                    } else {
                        Modifier.border(PreviewRingWidth, pensionRingColor(ringColor), CircleShape)
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** 조 고르기. 다섯 칩을 한 줄에 같은 폭으로 두고, 고른 칩만 진한 색으로 채운다. */
@Composable
private fun BandChips(
    value: Int?,
    onChange: (Int) -> Unit,
    enabled: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(LottoSpacing.sm),
    ) {
        for (band in 1..GROUP_COUNT) {
            val checked = band == value
            val container by animateColorAsState(
                if (checked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceContainerLowest,
                tween(CHIP_TRANSITION_MS),
            )
            val content by animateColorAsState(
                if (checked) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.onSurfaceVariant,
                tween(CHIP_TRANSITION_MS),
            )
            val shape = RoundedCornerShape(BandChipHeight / 2)
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(BandChipHeight)
                        .clip(shape)
                        .background(container)
                        .border(1.dp, if (checked) container else MaterialTheme.colorScheme.outlineVariant, shape)
                        // 누르면 바로 고른 칩이 바뀌므로 따로 누름 효과를 두지 않는다(템플릿 DESIGN.md 3장).
                        .selectable(
                            selected = checked,
                            enabled = enabled,
                            role = Role.RadioButton,
                            interactionSource = null,
                            indication = null,
                            onClick = { if (!checked) onChange(band) },
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$band" + stringResource(Res.string.group_title),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = content,
                )
            }
        }
    }
}
