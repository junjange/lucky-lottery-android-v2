package junjange.feature.mynumber

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import junjange.core.designsystem.components.ErrorRetryScreen
import junjange.core.designsystem.components.LottoButton
import junjange.core.designsystem.components.LottoIconButton
import junjange.core.designsystem.components.LottoPullToRefreshBox
import junjange.core.designsystem.components.LottoResult
import junjange.core.designsystem.components.LottoSegmentedControl
import junjange.core.designsystem.components.LottoTextButton
import junjange.core.designsystem.components.LottoToastHost
import junjange.core.designsystem.components.LottoWeakButton
import junjange.core.designsystem.components.showToast
import junjange.core.designsystem.theme.LottoShapeTokens
import junjange.core.designsystem.theme.LottoShapes
import junjange.core.designsystem.theme.LottoSpacing
import junjange.core.designsystem.theme.toLotteryColor
import junjange.core.domain.model.LotteryGetContent
import junjange.core.domain.model.LotteryGetNumbers
import junjange.core.domain.model.LottoType
import junjange.core.domain.model.PensionLotteryGetContent
import junjange.core.domain.model.PensionLotteryNumbers
import junjange.core.domain.model.Rank
import junjange.core.ui.component.EdgeFade
import junjange.core.ui.component.LocalTabBarSpace
import junjange.core.ui.component.LotteryCard
import junjange.core.ui.component.LotteryCardSkeleton
import junjange.core.ui.component.Lotto645WinningSection
import junjange.core.ui.component.LottoGroupChip
import junjange.core.ui.component.LottoLargeTitle
import junjange.core.ui.component.LottoNumberEntry
import junjange.core.ui.component.LottoNumberSection
import junjange.core.ui.component.LottoPensionBalls
import junjange.core.ui.component.PensionLotteryNumberEntry
import junjange.core.ui.component.lotteryRoundSubtitle
import junjange.core.ui.component.pensionBallColors
import junjange.core.ui.component.pensionRingColor
import junjange.core.ui.resources.ic_clover
import junjange.feature.mynumber.MyNumberContract.Effect.NavigateToGallery
import junjange.feature.mynumber.MyNumberContract.Effect.ShowMessage
import junjange.feature.mynumber.MyNumberContract.Event.DeleteAllLottery
import junjange.feature.mynumber.MyNumberContract.Event.DeleteAllPensionLottery
import junjange.feature.mynumber.MyNumberContract.Event.DeleteLottery
import junjange.feature.mynumber.MyNumberContract.Event.DeletePensionLottery
import junjange.feature.mynumber.MyNumberContract.Event.InsertLotteries
import junjange.feature.mynumber.MyNumberContract.Event.InsertPensionLotteries
import junjange.feature.mynumber.MyNumberContract.Event.LoadMoreLottery
import junjange.feature.mynumber.MyNumberContract.Event.LoadMorePensionLottery
import junjange.feature.mynumber.MyNumberContract.Event.LottoTextOfImage
import junjange.feature.mynumber.MyNumberContract.Event.PensionLottoTextOfImage
import junjange.feature.mynumber.MyNumberContract.Event.PickedImage
import junjange.feature.mynumber.MyNumberContract.Event.RefreshLottery
import junjange.feature.mynumber.MyNumberContract.Event.RefreshPensionLottery
import junjange.feature.mynumber.MyNumberContract.Event.ShowDialog
import junjange.feature.mynumber.MyNumberContract.PageLoadState
import junjange.feature.mynumber.MyNumberContract.PagedContent
import junjange.feature.mynumber.MyNumberContract.UserRoundId
import junjange.feature.mynumber.dialog.LotteryDeleteDialog
import junjange.feature.mynumber.resources.Res
import junjange.feature.mynumber.resources.add_numbers
import junjange.feature.mynumber.resources.add_sheet_lotto_title
import junjange.feature.mynumber.resources.add_sheet_pension_title
import junjange.feature.mynumber.resources.delete
import junjange.feature.mynumber.resources.delete_close
import junjange.feature.mynumber.resources.delete_count
import junjange.feature.mynumber.resources.delete_failed
import junjange.feature.mynumber.resources.delete_select_title
import junjange.feature.mynumber.resources.delete_selected_count
import junjange.feature.mynumber.resources.delete_success
import junjange.feature.mynumber.resources.deselect_all
import junjange.feature.mynumber.resources.edit
import junjange.feature.mynumber.resources.empty_lotto_description
import junjange.feature.mynumber.resources.empty_lotto_title
import junjange.feature.mynumber.resources.empty_pension_lotto_description
import junjange.feature.mynumber.resources.empty_pension_lotto_title
import junjange.feature.mynumber.resources.lottery_insert_failed
import junjange.feature.mynumber.resources.lotto_645_title
import junjange.feature.mynumber.resources.lotto_720_title
import junjange.feature.mynumber.resources.lotto_number_submitted
import junjange.feature.mynumber.resources.my_numbers_title
import junjange.feature.mynumber.resources.pension_lottery_insert_failed
import junjange.feature.mynumber.resources.pension_lottery_number_submitted
import junjange.feature.mynumber.resources.select_all
import junjange.feature.mynumber.resources.ticket_numbers_not_found
import junjange.feature.mynumber.resources.ticket_reading
import junjange.feature.mynumber.resources.winning_numbers_title
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import junjange.core.ui.resources.Res as UiRes

/**
 * 저장한 번호 묶음. 라벨을 한 번만 두고 행을 쌓는다.
 *
 * 행 사이를 살짝 띄운다. 붙여 두면 삭제 모드에서 연달아 고른 줄들의 배경이 한 덩어리로 뭉쳐
 * 몇 줄을 골랐는지 세기 어렵다.
 */
@Composable
internal fun SavedNumberList(
    label: String,
    rows: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(LottoSpacing.xxs)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(LottoSpacing.sm))
        rows()
    }
}

/**
 * 저장한 번호 한 줄. 왼쪽에 등수, 오른쪽에 번호.
 *
 * 셀마다 테두리를 둘러 표를 그리면 맞닿는 변이 두 겹이 되어 스프레드시트처럼 보인다.
 * 테두리를 없애고 등수 폭만 고정해서 행끼리 번호가 세로로 맞도록 한다.
 *
 * 삭제 모드에서는 행 전체가 하나의 선택 대상이 된다. 체크박스만 누를 수 있게 두면 24dp짜리
 * 과녁을 여러 번 겨눠야 하고, 번호를 보고 고르는 동작과 누르는 자리가 따로 놀게 된다.
 */
@Composable
internal fun SavedNumberRow(
    rank: Rank?,
    description: String,
    isDeleteMode: Boolean,
    checked: Boolean,
    onCheckedChange: () -> Unit,
    balls: @Composable RowScope.() -> Unit,
) {
    // 고른 줄의 배경이 둥근 모서리를 넘지 않게 자른다.
    // 화면 낭독기가 줄 하나를 "4등, 6, 12, 16, 20, 27, 39"처럼 한 번에 읽게 한다.
    // 예전에는 볼 하나하나를 따로 읽다가 마지막 번호가 빠지기도 했다.
    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(LottoShapes.small)
                // 자식 볼의 글자를 지우고 줄 이름을 하나로 붙인다. 이렇게 지우면 아래 toggleable의 정보도
                // 함께 사라지므로, 삭제 모드의 체크 역할·상태·누르기를 여기서 다시 넣는다.
                .clearAndSetSemantics {
                    contentDescription = description
                    if (isDeleteMode) {
                        role = Role.Checkbox
                        toggleableState = ToggleableState(checked)
                        onClick {
                            onCheckedChange()
                            true
                        }
                    }
                }.then(
                    if (isDeleteMode) {
                        Modifier.toggleable(
                            // 누르면 바로 고른 표시가 바뀌므로 따로 누름 효과를 두지 않는다(템플릿 DESIGN.md 3장).
                            interactionSource = null,
                            indication = null,
                            value = checked,
                            role = Role.Checkbox,
                            onValueChange = { onCheckedChange() },
                        )
                    } else {
                        Modifier
                    },
                ),
        shape = LottoShapes.small,
        // 고른 줄은 배경으로 표시한다. 지울 대상이라 빨강이 맞아 보이지만, 여러 줄이 붉게 물들면
        // 목록 전체가 경고처럼 읽힌다. 되돌릴 수 없다는 신호는 하단 버튼 하나로 충분하다.
        color =
            if (isDeleteMode && checked) {
                MaterialTheme.colorScheme.surfaceContainerHigh
            } else {
                Color.Transparent
            },
    ) {
        Row(
            modifier = Modifier.height(44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LottoSpacing.xs),
        ) {
            Box(
                modifier = Modifier.width(RankSlotWidth),
                contentAlignment = Alignment.Center,
            ) {
                if (isDeleteMode) {
                    // 행이 토글을 맡으므로 체크박스는 상태만 보여준다. 둘 다 누를 수 있으면
                    // 체크박스 위에서만 누름이 따로 잡히고 접근성 노드도 두 개가 된다.
                    CircleCheck(checked = checked)
                } else {
                    RankBadge(rank = rank)
                }
            }
            balls()
        }
    }
}

/** 크게 당첨된 등수. 진한 배지로 올린다. 연금복권 보너스는 월 100만원씩 10년이라 여기에 든다. */
private val TopRanks = setOf(Rank.FIRST, Rank.SECOND, Rank.THIRD, Rank.BONUS)

/** 그 밖의 당첨 등수. 옅은 배지로 둔다. */
private val MinorRanks = setOf(Rank.FOURTH, Rank.FIFTH, Rank.SIXTH, Rank.SEVENTH)

/** 옅은 배지 바탕의 브랜드 색 진하기. */
private const val WEAK_BADGE_ALPHA = 0.12f

/**
 * 등수 배지. 1~3등(과 연금 보너스)은 진하게, 나머지 당첨은 옅게, 낙첨과 미발표는 회색으로 둔다.
 *
 * 예전에는 당첨이면 모두 같은 진한 초록이라 1등과 4등이 똑같아 보였다.
 * 'NONE만 아니면 당첨'으로 두면 추첨 전(미발표)까지 당첨으로 칠해진다. 등수 코드를 직접 확인한다.
 */
@Composable
private fun RankBadge(rank: Rank?) {
    val (container, content) =
        when (rank) {
            in TopRanks -> {
                MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
            }

            in MinorRanks -> {
                MaterialTheme.colorScheme.primary.copy(alpha = WEAK_BADGE_ALPHA) to MaterialTheme.colorScheme.primary
            }

            else -> {
                MaterialTheme.colorScheme.surfaceContainer to MaterialTheme.colorScheme.onSurfaceVariant
            }
        }
    Surface(
        shape = LottoShapes.small,
        color = container,
        contentColor = content,
    ) {
        // 칸 폭(52dp)이 고정이라 글자 크기를 키우면 '미발표'가 '미…'로 잘렸다. 칸을 넓히면 360dp 화면에서
        // 번호 줄이 넘친다(276/280dp). 들어가지 않을 때만 글자를 줄여 칸에 맞춘다.
        BasicText(
            modifier =
                Modifier.padding(
                    horizontal = RankBadgeHorizontalPadding,
                    vertical = LottoSpacing.xs,
                ),
            text = rank.title(),
            style = MaterialTheme.typography.labelMedium.copy(color = content, textAlign = TextAlign.Center),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = MaterialTheme.typography.labelMedium.fontSize),
        )
    }
}

/** 동그라미 체크 크기. */
private val CircleCheckSize = 24.dp

/**
 * 지울 번호 고르기 표시. 고르면 초록 동그라미에 흰 체크, 아니면 회색 동그라미에 흰 체크.
 * 행 전체가 누름을 받으므로 이것은 상태만 보여준다. 예전에는 Material 사각 체크박스였다.
 */
@Composable
private fun CircleCheck(checked: Boolean) {
    Box(
        modifier =
            Modifier
                .size(CircleCheckSize)
                .background(
                    if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                    CircleShape,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            // 고른 칸은 primary 위의 글자색, 안 고른 칸은 회색 위의 흰 체크. 다크 모드 primary는 밝은 초록이라 흰색은 대비가 낮다.
            tint = if (checked) MaterialTheme.colorScheme.onPrimary else Color.White,
            modifier = Modifier.size(16.dp),
        )
    }
}

/**
 * 등수 배지 자리 폭.
 *
 * "미발표"가 가장 긴 값이다. labelMedium은 13sp라 한글 세 글자가 약 39dp, 배지 좌우 여백 6dp씩을 더하면
 * 51dp로 이 52dp 안에 들어간다. 예전에는 12sp로 계산하고 여백을 8dp씩 둬서 실제로는 55dp가 필요했고
 * "미발…"로 잘렸다. 삭제 모드의 동그라미 체크(24dp)도 이 안에 들어간다.
 * 폭을 56dp로 되돌리지 않은 것은 그만큼 오른쪽 볼 사이 간격이 줄기 때문이다(360dp 화면 기준).
 */
private val RankSlotWidth = 52.dp

/** 등수 배지 좌우 여백. [RankSlotWidth] 주석의 계산을 따른다. */
private val RankBadgeHorizontalPadding = 6.dp

/** 저장한 6/45 번호 볼 크기. 두 자리 숫자가 들어가므로 연금복권보다 크다. */
internal val SavedBallSize = 30.dp

/** 저장한 연금복권 볼 크기. 한 행에 조 칩 + 볼 여섯 개가 들어가야 해서 더 작다. */
internal val SavedPensionBallSize = 26.dp

/**
 * 저장한 6/45 번호 한 알.
 *
 * 맞은 번호만 실제 색으로 채우고 나머지는 뉴트럴로 눕힌다. 어느 번호가 맞았는지가
 * 이 화면에서 가장 먼저 읽혀야 하는 정보이므로 색을 그 신호로만 쓴다.
 */
@Composable
fun MyLotteryBall(
    isSuccess: Boolean,
    lottoTitle: String,
    color: Color,
) {
    Surface(
        modifier = Modifier.size(SavedBallSize),
        shape = CircleShape,
        color = if (isSuccess) color else MaterialTheme.colorScheme.surfaceContainer,
        contentColor = if (isSuccess) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = lottoTitle,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleSmall,
            )
        }
    }
}

/** 저장한 연금복권 번호 한 알. 실물이 흰 볼에 색 테두리라 맞은 자리만 테두리를 준다. */
@Composable
fun MyPensionLotteryBall(
    isSuccess: Boolean,
    lottoTitle: String,
    index: Int,
) {
    Surface(
        modifier = Modifier.size(SavedPensionBallSize),
        border = if (isSuccess) BorderStroke(3.dp, pensionRingColor(pensionBallColors[index])) else null,
        shape = CircleShape,
        color =
            if (isSuccess) {
                MaterialTheme.colorScheme.surfaceContainerLowest
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        contentColor =
            if (isSuccess) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = lottoTitle,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleSmall,
            )
        }
    }
}
