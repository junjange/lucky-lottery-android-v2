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
import junjange.core.domain.model.LottoPick
import junjange.core.domain.model.LottoType
import junjange.core.domain.model.PensionLotteryGetContent
import junjange.core.domain.model.PensionLotteryNumbers
import junjange.core.domain.model.PensionPick
import junjange.core.domain.model.Rank
import junjange.core.domain.model.TicketPick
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

// BackHandler는 실험 API라 OptIn이 필요하다. NavigationEventHandler로 옮길 때 함께 지운다.

/**
 * @param onChromeHidden 하단 탭 바를 감출지 셸에 알린다. 하단 내비게이션은 Android는 상위 Scaffold,
 *   iOS는 SwiftUI TabView가 들고 있어 이 화면이 직접 치울 수 없다. 삭제 모드에서는 하단이
 *   삭제 버튼 하나만 남아야 하고, 번호를 담는 화면은 전체 화면이라 탭 바가 함께 사라져야 한다.
 * @param openEntry 번호 담기 화면을 셸이 띄울 때(iOS 시스템 전체 화면). null이면 이 화면 위에 덮는다(Android).
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MyNumberScreen(
    viewModel: MyNumberViewModel,
    onChromeHidden: (Boolean) -> Unit = {},
    openEntry: ((type: LottoType, onSubmit: (List<TicketPick>) -> Unit) -> Unit)? = null,
) {
    val state by viewModel.state.collectAsState()
    val tabs = listOf(Res.string.lotto_645_title, Res.string.lotto_720_title)
    val pagerState = rememberPagerState(pageCount = { tabs.size })

    val launchImagePicker =
        rememberLotteryImagePicker { imagePath ->
            when (pagerState.currentPage) {
                0 -> viewModel.event(LottoTextOfImage(imagePath = imagePath))
                1 -> viewModel.event(PensionLottoTextOfImage(imagePath = imagePath))
            }
        }

    var isDeleteMode by remember { mutableStateOf(false) }
    var isAllSelected by remember { mutableStateOf(false) }

    // 번호를 담는 전체 화면을 띄울 복권 종류. null이면 목록을 보여준다.
    // 화면이 다시 만들어져도 열려 있던 번호 고르기 화면을 그대로 둔다(고르던 번호도 함께 남는다).
    var entryType by rememberSaveable { mutableStateOf<LottoType?>(null) }

    val deleteLottery = remember { mutableStateListOf<UserRoundId>() }
    val deletePensionLottery = remember { mutableStateListOf<UserRoundId>() }

    val snackbarHostState = remember { SnackbarHostState() }

    val isChromeHidden = isDeleteMode || entryType != null

    LaunchedEffect(isChromeHidden) { onChromeHidden(isChromeHidden) }

    // 삭제 모드에서 뒤로 가면 모드만 벗어난다. 걸어두지 않으면 Android에서 앱이 그대로 종료된다.
    // 번호를 담는 화면은 저장하지 않은 것을 되물어야 해서 그 화면이 직접 뒤로 가기를 받는다.
    // CMP 1.10의 BackHandler는 NavigationEventHandler로 옮기라고 deprecated다. 그런데 그 API가 Android에서
    // 뒤로 가기를 받으려면 activity 1.12 이상이 필요하고, 지금은 1.10.1이다. 바꾸면 Android 뒤로 가기가
    // 이 핸들러에 오지 않을 수 있어 activity를 올릴 때 함께 옮긴다.
    @Suppress("DEPRECATION")
    BackHandler(enabled = isDeleteMode) {
        isDeleteMode = false
        isAllSelected = false
        deleteLottery.clear()
        deletePensionLottery.clear()
    }

    // 이 상태로 화면을 벗어나면 탭 바가 사라진 채로 남는다.
    DisposableEffect(Unit) {
        onDispose { onChromeHidden(false) }
    }

    // 화면이 다시 보일 때마다 갱신한다.
    //
    // LaunchedEffect(Unit)로는 첫 컴포지션에서 한 번만 돌았다. iOS에서 탭 콘텐츠는 SwiftUI가
    // 살려 두므로, 다른 탭에 다녀와도 컴포지션이 그대로 남아 목록이 갱신되지 않았다
    // (예: 홈에서 새 회차가 발표된 뒤 돌아와도 등수가 '미발표'로 남았다).
    //
    // CMP의 Lifecycle은 뷰 컨트롤러의 viewWillAppear를 따르므로 탭이 다시 보이는 순간
    // RESUMED가 온다. Android도 같은 신호를 쓴다.
    LifecycleResumeEffect(Unit) {
        viewModel.event(RefreshLottery)
        viewModel.event(RefreshPensionLottery)
        onPauseOrDispose {}
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is NavigateToGallery -> {
                    launchImagePicker()
                }

                is ShowMessage -> {
                    val message =
                        when (effect.message) {
                            MyNumberMessage.LOTTERY_INSERT_FAILED -> getString(Res.string.lottery_insert_failed)
                            MyNumberMessage.PENSION_LOTTERY_INSERT_FAILED -> getString(Res.string.pension_lottery_insert_failed)
                            MyNumberMessage.LOTTERY_INSERT_SUCCESS -> getString(Res.string.lotto_number_submitted)
                            MyNumberMessage.PENSION_LOTTERY_INSERT_SUCCESS -> getString(Res.string.pension_lottery_number_submitted)
                            MyNumberMessage.DELETE_SUCCESS -> getString(Res.string.delete_success)
                            MyNumberMessage.DELETE_FAILED -> getString(Res.string.delete_failed)
                            MyNumberMessage.TICKET_NUMBERS_NOT_FOUND -> getString(Res.string.ticket_numbers_not_found)
                        }
                    val isError =
                        effect.message in
                            setOf(
                                MyNumberMessage.LOTTERY_INSERT_FAILED,
                                MyNumberMessage.PENSION_LOTTERY_INSERT_FAILED,
                                MyNumberMessage.DELETE_FAILED,
                                MyNumberMessage.TICKET_NUMBERS_NOT_FOUND,
                            )
                    snackbarHostState.showToast(message, isError = isError)
                }
            }
        }
    }

    // 삭제 모드에서는 페이저 스와이프를 막아 두므로 선택은 항상 지금 보고 있는 탭의 것이다.
    val isLotteryPage = pagerState.currentPage == 0
    val selectedCount = if (isLotteryPage) deleteLottery.size else deletePensionLottery.size
    val endReached = if (isLotteryPage) state.lottery.endReached else state.pensionLottery.endReached

    if (state.isDeleteLotteryDialogShowing) {
        LotteryDeleteDialog(
            count = selectedCount,
            onDismiss = { viewModel.event(ShowDialog(isDialogShowing = false)) },
            okClick = {
                // '전체 선택'은 화면에 불러온 것만 체크한다. 마지막 페이지까지 다 불러온 뒤라면
                // 전체 삭제와 결과가 같아서 쿼리 한 번으로 끝내고, 아니라면 고른 것만 지운다.
                // 그러지 않으면 아직 못 본 회차까지 사라져 화면에 보인 개수와 결과가 어긋난다.
                val deleteAll = isAllSelected && endReached
                if (isLotteryPage) {
                    if (deleteAll) {
                        viewModel.event(DeleteAllLottery)
                    } else if (deleteLottery.isNotEmpty()) {
                        viewModel.event(DeleteLottery(deleteLottery.toList()))
                    }
                } else {
                    if (deleteAll) {
                        viewModel.event(DeleteAllPensionLottery)
                    } else if (deletePensionLottery.isNotEmpty()) {
                        viewModel.event(DeletePensionLottery(deletePensionLottery.toList()))
                    }
                }

                deleteLottery.clear()
                deletePensionLottery.clear()
                isAllSelected = false
                viewModel.event(ShowDialog(isDialogShowing = false))
                isDeleteMode = false
            },
        )
    }

    var isAddSheetOpen by remember { mutableStateOf(false) }

    fun openNumberEntry() {
        val type = if (isLotteryPage) LottoType.LOTTO645 else LottoType.LOTTO720
        if (openEntry != null) {
            // iOS: 셸이 시스템 전체 화면(닫기 X + 시스템 내비게이션 바)으로 띄운다.
            openEntry(type) { picks ->
                if (type == LottoType.LOTTO645) {
                    viewModel.event(InsertLotteries(picks.filterIsInstance<LottoPick>()))
                } else {
                    viewModel.event(InsertPensionLotteries(picks.filterIsInstance<PensionPick>()))
                }
            }
        } else {
            entryType = type
        }
    }

    if (isAddSheetOpen) {
        AddNumbersSheet(
            title =
                stringResource(
                    if (isLotteryPage) Res.string.add_sheet_lotto_title else Res.string.add_sheet_pension_title,
                ),
            onDismiss = { isAddSheetOpen = false },
            onPickDirectly = ::openNumberEntry,
            onPickFromPhoto = { viewModel.event(PickedImage) },
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MyNumberContent(
            tabs = tabs,
            pagerState = pagerState,
            lotteryContent = state.lottery,
            pensionLotteryContent = state.pensionLottery,
            deleteLottery = deleteLottery,
            deletePensionLottery = deletePensionLottery,
            isDeleteMode = isDeleteMode,
            selectedCount = selectedCount,
            snackbarHostState = snackbarHostState,
            onAddClick = { isAddSheetOpen = true },
            onEditClicked = { isDeleteMode = true },
            onRefreshLottery = { viewModel.event(RefreshLottery) },
            onRefreshPensionLottery = { viewModel.event(RefreshPensionLottery) },
            onLoadMoreLottery = { viewModel.event(LoadMoreLottery) },
            onLoadMorePensionLottery = { viewModel.event(LoadMorePensionLottery) },
            checkedLottery = { lotteryGetNumber ->
                isAllSelected = false
                if (deleteLottery.contains(lotteryGetNumber)) {
                    deleteLottery.remove(lotteryGetNumber)
                } else {
                    deleteLottery.add(lotteryGetNumber)
                }
            },
            checkedPensionLottery = { pensionLotteryNumbers ->
                isAllSelected = false
                if (deletePensionLottery.contains(pensionLotteryNumbers)) {
                    deletePensionLottery.remove(pensionLotteryNumbers)
                } else {
                    deletePensionLottery.add(pensionLotteryNumbers)
                }
            },
            // 고른 게 없으면 삭제 버튼 자체가 비활성이므로 여기서 다시 걸러낼 필요가 없다.
            onDeleteLotteryClicked = { viewModel.event(ShowDialog(isDialogShowing = true)) },
            isAllSelected = isAllSelected,
            onSelectAllClicked = {
                if (isAllSelected) {
                    deleteLottery.clear()
                    deletePensionLottery.clear()
                    isAllSelected = false
                } else {
                    when (pagerState.currentPage) {
                        0 -> {
                            deleteLottery.clear()
                            state.lottery.items.forEach { content ->
                                content.lotteryGetNumbers.forEach { number ->
                                    deleteLottery.add(UserRoundId(round = content.round, id = number.id))
                                }
                            }
                        }

                        1 -> {
                            deletePensionLottery.clear()
                            state.pensionLottery.items.forEach { content ->
                                content.pensionLotteryNumbers.forEach { number ->
                                    deletePensionLottery.add(UserRoundId(round = content.round, id = number.id))
                                }
                            }
                        }
                    }
                    isAllSelected = true
                }
            },
            onDeleteLotteryCancelClicked = {
                isDeleteMode = false
                isAllSelected = false
                deleteLottery.clear()
                deletePensionLottery.clear()
            },
        )

        // 목록을 덮는다. 목록을 조건부로 빼버리면 스크롤 위치를 잃고, 닫고 돌아왔을 때 맨 위로 튄다.
        //
        // 복권 종류마다 따로 감싼다. 하나로 묶고 안에서 종류를 분기하면, 닫힐 때
        // entryType이 null이 되면서 내용이 먼저 비어 버려 내려가는 애니메이션에 아무것도 안 보인다.
        NumberEntryOverlay(visible = entryType == LottoType.LOTTO645) {
            LottoNumberEntry(
                onClose = { entryType = null },
                onSubmit = { lotteries ->
                    entryType = null
                    viewModel.event(InsertLotteries(lotteries))
                },
            )
        }

        NumberEntryOverlay(visible = entryType == LottoType.LOTTO720) {
            PensionLotteryNumberEntry(
                onClose = { entryType = null },
                onSubmit = { pensionLotteries ->
                    entryType = null
                    viewModel.event(InsertPensionLotteries(pensionLotteries))
                },
            )
        }

        if (state.isLoading) {
            TicketReadingOverlay()
        }
    }
}

/**
 * 사진에서 번호를 읽는 동안(몇 초) 화면을 덮는다. 아무 표시가 없으면 사용자는 사진 고르기가
 * 실패한 줄 알고 다시 누른다. 덮는 동안 아래 화면은 눌리지 않는다.
 */
@Composable
private fun TicketReadingOverlay() {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center,
    ) {
        val reading = stringResource(Res.string.ticket_reading)
        Column(
            modifier =
                Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, LottoShapeTokens.card)
                    .padding(horizontal = LottoSpacing.xl, vertical = LottoSpacing.lg)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                strokeWidth = 2.5.dp,
                trackColor = Color.Transparent,
            )
            Spacer(modifier = Modifier.height(LottoSpacing.md))
            Text(
                text = reading,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** 첫 불러오기 동안의 카드 모양 스켈레톤. 짧은 로딩에서 깜빡이지 않게 0.5초 뒤에 나타난다. */
@Composable
internal fun MyNumberSkeleton() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SKELETON_DELAY_MILLIS)
        visible = true
    }
    if (!visible) return
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = LottoSpacing.screenHorizontal, vertical = LottoSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(LottoSpacing.base),
    ) {
        repeat(2) { LotteryCardSkeleton(ballCount = SKELETON_BALLS) }
    }
}

/** 스켈레톤이 나타나기까지 기다리는 시간. */
private const val SKELETON_DELAY_MILLIS = 500L

/** 스켈레톤 카드의 볼 수(번호 여섯 + 보너스). */
private const val SKELETON_BALLS = 7

/**
 * 번호 담기 화면을 목록 위에 띄우는 자리.
 *
 * 아래에서 올라오고 아래로 내려간다. 닫기(X)로 빠져나가는 화면이라 iOS의 모달 제시와 같은
 * 방향을 쓴다. 뒤로 가기(←)로 빠져나가는 화면은 오른쪽에서 들어오는 것과 구분된다.
 */
@Composable
private fun BoxScope.NumberEntryOverlay(
    visible: Boolean,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(initialOffsetY = { it }),
        exit = slideOutVertically(targetOffsetY = { it }),
    ) {
        // 불투명하게 덮어야 뒤 목록이 비쳐 보이지 않는다.
        Surface(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}
