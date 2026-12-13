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
    openEntry: ((type: LottoType, onSubmit: (List<List<String>>) -> Unit) -> Unit)? = null,
) {
    val state by viewModel.state.collectAsState()
    val tabs = listOf(Res.string.lotto_645_title, Res.string.lotto_720_title)
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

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
            openEntry(type) { rows ->
                if (type == LottoType.LOTTO645) {
                    viewModel.event(InsertLotteries(rows))
                } else {
                    viewModel.event(InsertPensionLotteries(rows))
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
private fun MyNumberSkeleton() {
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

/**
 * 복권 종류 선택.
 *
 * 밑줄 탭 대신 세그먼트 컨트롤을 쓴다. 종류가 둘뿐이고 서로 배타적인 선택이라
 * 두 칸이 한눈에 다 보이는 편이 지금 무엇을 보고 있는지 읽기 쉽다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LotteryTypeTabs(
    tabs: List<StringResource>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    // 상태바 여백은 위의 큰 제목이 이미 비워 둔다. 여기서 또 넣으면 제목과 탭 사이에
    // 상태바 높이만큼(iPhone 17에서 59pt) 빈 자리가 생긴다.
    LottoSegmentedControl(
        modifier =
            Modifier.padding(
                start = LottoSpacing.screenHorizontal,
                end = LottoSpacing.screenHorizontal,
                bottom = LottoSpacing.md,
            ),
        options = tabs.map { stringResource(it) },
        selectedIndex = selectedIndex,
        onSelect = onSelect,
    )
}

/**
 * 삭제 모드 상단 바.
 *
 * 예전에는 '취소 / 전체 선택 / 삭제' 세 개가 글자 링크로만 붙어 있어서, 지금 몇 개를 고른 건지
 * 알 수 없고 되돌릴 수 없는 삭제가 손이 잘 닿는 곳도 아닌 맨 위 구석에 있었다.
 * 여기서는 고른 개수만 알려주고, 실행은 엄지가 닿는 하단 바로 내린다.
 *
 * 탭 루트 위에 잠깐 겹치는 선택용 바라 iOS에서도 Compose로 그린다(시스템 내비게이션 바는 탭 루트에서
 * 숨겨져 있다). 모양은 다른 상단 바와 같게 가운데 정렬, 제목 17 SemiBold로 맞춘다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeleteModeTopBar(
    selectedCount: Int,
    isAllSelected: Boolean,
    onSelectAllClicked: () -> Unit,
    onCancelClicked: () -> Unit,
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text =
                    if (selectedCount == 0) {
                        stringResource(Res.string.delete_select_title)
                    } else {
                        stringResource(Res.string.delete_selected_count, selectedCount)
                    },
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
                maxLines = 1,
            )
        },
        navigationIcon = {
            LottoIconButton(onClick = onCancelClicked) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(Res.string.delete_close),
                )
            }
        },
        actions = {
            LottoTextButton(onClick = onSelectAllClicked) {
                Text(
                    text =
                        stringResource(
                            if (isAllSelected) Res.string.deselect_all else Res.string.select_all,
                        ),
                )
            }
        },
    )
}

/**
 * 삭제 모드 하단 바. 고른 개수를 버튼 글자에 넣어 몇 개가 사라지는지 누르기 전에 보이게 한다.
 *
 * 하나도 고르지 않았으면 비활성으로 둔다. 예전에는 눌리긴 하고 '삭제할 번호가 없어요' 스낵바가
 * 떴는데, 누를 수 있는 버튼이 거절하는 것보다 아예 못 누르는 편이 덜 헷갈린다.
 */
@Composable
private fun DeleteModeBottomBar(
    selectedCount: Int,
    onDeleteClicked: () -> Unit,
) {
    // 탭 바가 내려간 자리에 놓이므로 시스템 영역(Android 내비게이션 바, iOS 홈 인디케이터)만큼 띄운다.
    // 예전에는 띄우지 않아 Android에서 버튼이 내비게이션 바 밑에 깔렸다.
    Surface(color = MaterialTheme.colorScheme.surface) {
        LottoButton(
            modifier =
                Modifier
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .fillMaxWidth()
                    .padding(
                        horizontal = LottoSpacing.screenHorizontal,
                        vertical = LottoSpacing.md,
                    ).height(56.dp),
            onClick = onDeleteClicked,
            enabled = selectedCount > 0,
            shape = LottoShapeTokens.button,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
        ) {
            Text(
                text =
                    if (selectedCount == 0) {
                        stringResource(Res.string.delete)
                    } else {
                        stringResource(Res.string.delete_count, selectedCount)
                    },
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

/**
 * 목록 끝에 가까워지면 다음 페이지를 불러온다.
 *
 * @param enabled 삭제 모드에서는 끈다. 켜 두면 '전체 선택' 뒤 스크롤할 때 체크되지 않은 다음 페이지가 붙고,
 *   끝까지 내려가 '모두 불러옴'이 되는 순간 전체 삭제가 실행돼 고르지 않은 번호까지 지워졌다.
 */
@Composable
private fun LazyListState.OnLoadMore(
    enabled: Boolean,
    onLoadMore: () -> Unit,
) {
    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@derivedStateOf false
            lastVisible >= layoutInfo.totalItemsCount - 3
        }
    }
    LaunchedEffect(shouldLoadMore, enabled) {
        if (shouldLoadMore && enabled) onLoadMore()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyNumberContent(
    tabs: List<StringResource>,
    pagerState: PagerState,
    lotteryContent: PagedContent<LotteryGetContent>,
    pensionLotteryContent: PagedContent<PensionLotteryGetContent>,
    deleteLottery: List<UserRoundId>,
    deletePensionLottery: List<UserRoundId>,
    isDeleteMode: Boolean,
    selectedCount: Int,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit,
    onEditClicked: () -> Unit,
    onRefreshLottery: () -> Unit,
    onRefreshPensionLottery: () -> Unit,
    onLoadMoreLottery: () -> Unit,
    onLoadMorePensionLottery: () -> Unit,
    checkedLottery: (userRoundId: UserRoundId) -> Unit,
    checkedPensionLottery: (userRoundId: UserRoundId) -> Unit,
    onDeleteLotteryClicked: () -> Unit,
    isAllSelected: Boolean,
    onSelectAllClicked: () -> Unit,
    onDeleteLotteryCancelClicked: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        // 위는 각 상단 바가, 아래는 상위 Scaffold의 내비게이션 바(iOS는 셸의 safe area)가
        // 이미 시스템 영역을 비워 둔다. 여기서 또 넣으면 목록 아래에 빈 띠가 생긴다.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            LottoToastHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = LocalTabBarSpace.current),
            )
        },
        topBar = {
            if (isDeleteMode) {
                DeleteModeTopBar(
                    selectedCount = selectedCount,
                    isAllSelected = isAllSelected,
                    onSelectAllClicked = onSelectAllClicked,
                    onCancelClicked = onDeleteLotteryCancelClicked,
                )
            } else {
                // 탭 루트라 다른 루트와 같이 큰 제목을 쓴다. 예전에는 제목 없이 탭만 있어서
                // 어느 탭에 들어와 있는지는 알아도 화면 이름은 하단 탭 바에서만 읽혔다.
                //
                // 홈·설정과 달리 제목이 스크롤에 따라 올라가지 않는다. 이 화면은 페이저라
                // 좌우 두 목록이 각자 스크롤하는데, 제목이 그중 하나에 딸려 움직이면
                // 탭을 넘길 때마다 제목이 다른 자리에 있게 된다.
                //
                // 오른쪽 '편집'은 지울 번호를 고르는 모드로 들어간다. 보고 있는 목록이 비어 있으면 감춘다.
                // 비어 있는데 들어가면 고를 것이 없어 취소로만 빠져나올 수 있었다.
                val hasNumbers =
                    if (pagerState.currentPage == 0) {
                        lotteryContent.items.isNotEmpty()
                    } else {
                        pensionLotteryContent.items.isNotEmpty()
                    }
                Column {
                    LottoLargeTitle(
                        title = stringResource(Res.string.my_numbers_title),
                        trailing =
                            if (hasNumbers) {
                                { LottoWeakButton(text = stringResource(Res.string.edit), onClick = onEditClicked) }
                            } else {
                                null
                            },
                    )
                    LotteryTypeTabs(
                        tabs = tabs,
                        selectedIndex = pagerState.currentPage,
                        onSelect = { index -> coroutineScope.launch { pagerState.scrollToPage(index) } },
                    )
                }
            }
        },
        bottomBar = {
            if (isDeleteMode) {
                DeleteModeBottomBar(
                    selectedCount = selectedCount,
                    onDeleteClicked = onDeleteLotteryClicked,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isDeleteMode,
            ) { page ->
                when (page) {
                    0 -> {
                        MyLotteryContent(
                            contents = lotteryContent,
                            isDeleteMode = isDeleteMode,
                            deleteLottery = deleteLottery,
                            onAddClick = onAddClick,
                            onRefresh = onRefreshLottery,
                            onLoadMore = onLoadMoreLottery,
                            checkedLottery = checkedLottery,
                        )
                    }

                    1 -> {
                        MyPensionLotteryContent(
                            contents = pensionLotteryContent,
                            isDeleteMode = isDeleteMode,
                            deletePensionLottery = deletePensionLottery,
                            onAddClick = onAddClick,
                            onRefresh = onRefreshPensionLottery,
                            onLoadMore = onLoadMorePensionLottery,
                            checkedPensionLottery = checkedPensionLottery,
                        )
                    }
                }
            }
            // 위 탭(로또 / 연금복권) 밑으로 지나가는 카드를 바탕색으로 흐리게 가린다. 예전에는 탭 아래 선에서
            // 카드가 뚝 잘렸다. 카드마다 위아래 8 여백이 있어 멈춰 있는 카드는 덮지 않는다.
            EdgeFade(
                height = LottoSpacing.sm,
                fromTop = true,
                modifier = Modifier.align(Alignment.TopCenter),
                color = MaterialTheme.colorScheme.background,
                solid = 0f,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyLotteryContent(
    contents: PagedContent<LotteryGetContent>,
    deleteLottery: List<UserRoundId>,
    isDeleteMode: Boolean,
    onAddClick: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    checkedLottery: (userRoundId: UserRoundId) -> Unit,
) {
    val lazyListState = rememberLazyListState()

    lazyListState.OnLoadMore(enabled = !isDeleteMode, onLoadMore = onLoadMore)

    LottoPullToRefreshBox(
        isRefreshing = contents.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        if (contents.loadState == PageLoadState.Error) {
            ErrorRetryScreen(onRetry = onRefresh)
            return@LottoPullToRefreshBox
        }

        if (contents.items.isEmpty()) {
            if (contents.loadState == PageLoadState.Loading) {
                // 처음 불러오는 동안 목록 자리를 비워 두지 않는다. 홈과 같은 카드 모양 스켈레톤을 둔다.
                MyNumberSkeleton()
            }
            if (contents.loadState == PageLoadState.Idle) {
                // 비어 있을 때는 맨 위 '번호 담기' 줄 대신 가운데 버튼 하나로 담기를 안내한다.
                LottoResult(
                    figure = painterResource(UiRes.drawable.ic_clover),
                    title = stringResource(Res.string.empty_lotto_title),
                    description = stringResource(Res.string.empty_lotto_description),
                    buttonText = stringResource(Res.string.add_numbers),
                    onButtonClick = onAddClick,
                )
            }
        } else {
            LazyColumn(
                state = lazyListState,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!isDeleteMode) {
                    item(key = "add") { AddNumbersRow(onClick = onAddClick) }
                }

                items(contents.items.size) {
                    val lotteryGetContent = contents.items[it]

                    LotteryCard(
                        modifier =
                            Modifier.padding(
                                horizontal = LottoSpacing.screenHorizontal,
                                vertical = LottoSpacing.sm,
                            ),
                        title = stringResource(Res.string.lotto_645_title),
                        subtitle =
                            lotteryRoundSubtitle(
                                round = lotteryGetContent.round,
                                winningDate = lotteryGetContent.winningDate,
                            ),
                    ) {
                        lotteryGetContent.winningLotteryNumbers?.let { winning ->
                            Lotto645WinningSection(
                                numbers =
                                    listOf(
                                        winning.firstNum,
                                        winning.secondNum,
                                        winning.thirdNum,
                                        winning.fourthNum,
                                        winning.fifthNum,
                                        winning.sixthNum,
                                    ),
                                bonus = winning.bonusNum,
                                size = SavedBallSize,
                            )
                            Spacer(modifier = Modifier.height(LottoSpacing.base))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(LottoSpacing.base))
                        }

                        MyLotteryNumber(
                            round = lotteryGetContent.round,
                            lotteryGetNumbers = lotteryGetContent.lotteryGetNumbers,
                            isDeleteMode = isDeleteMode,
                            deleteLottery = deleteLottery,
                            checkedLottery = checkedLottery,
                        )
                    }
                }

                // 마지막 카드 아래 여유. iOS는 탭 바 밑으로 스크롤되므로 바 높이도 더한다.
                item {
                    Spacer(modifier = Modifier.height(LottoSpacing.base + LocalTabBarSpace.current))
                }
            }
        }
    }
}

@Composable
fun MyLotteryNumber(
    round: Int,
    lotteryGetNumbers: List<LotteryGetNumbers>,
    isDeleteMode: Boolean,
    deleteLottery: List<UserRoundId>,
    checkedLottery: (userRoundId: UserRoundId) -> Unit,
) {
    SavedNumberList(label = stringResource(Res.string.my_numbers_title)) {
        lotteryGetNumbers.forEach { lotteryGetNumber ->
            val userRoundId = UserRoundId(round = round, id = lotteryGetNumber.id)

            SavedNumberRow(
                rank = lotteryGetNumber.rank,
                description =
                    listOf(
                        lotteryGetNumber.rank.title(),
                        lotteryGetNumber.firstNum,
                        lotteryGetNumber.secondNum,
                        lotteryGetNumber.thirdNum,
                        lotteryGetNumber.fourthNum,
                        lotteryGetNumber.fifthNum,
                        lotteryGetNumber.sixthNum,
                    ).joinToString(", "),
                isDeleteMode = isDeleteMode,
                checked = deleteLottery.contains(userRoundId),
                onCheckedChange = { checkedLottery(userRoundId) },
            ) {
                val numbers =
                    listOf(
                        lotteryGetNumber.firstNum,
                        lotteryGetNumber.secondNum,
                        lotteryGetNumber.thirdNum,
                        lotteryGetNumber.fourthNum,
                        lotteryGetNumber.fifthNum,
                        lotteryGetNumber.sixthNum,
                    )
                // 볼 여섯 개는 한 덩어리로 묶어 안쪽 간격을 따로 준다.
                // 360dp 기준 폭: 등수 52 + 행 간격 4 + (볼 30×6 + 간격 8×5) = 276dp ≤ 카드 안쪽 280dp.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(LottoSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    numbers.forEachIndexed { index, number ->
                        MyLotteryBall(
                            isSuccess = lotteryGetNumber.correctNumbers?.getOrNull(index) == true,
                            lottoTitle = number.toString(),
                            color = number.toLotteryColor(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPensionLotteryContent(
    contents: PagedContent<PensionLotteryGetContent>,
    deletePensionLottery: List<UserRoundId>,
    isDeleteMode: Boolean,
    checkedPensionLottery: (userRoundId: UserRoundId) -> Unit,
    onAddClick: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
) {
    val lazyListState = rememberLazyListState()

    lazyListState.OnLoadMore(enabled = !isDeleteMode, onLoadMore = onLoadMore)

    LottoPullToRefreshBox(
        isRefreshing = contents.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        if (contents.loadState == PageLoadState.Error) {
            ErrorRetryScreen(onRetry = onRefresh)
            return@LottoPullToRefreshBox
        }
        if (contents.items.isEmpty()) {
            if (contents.loadState == PageLoadState.Loading) {
                // 처음 불러오는 동안 목록 자리를 비워 두지 않는다. 홈과 같은 카드 모양 스켈레톤을 둔다.
                MyNumberSkeleton()
            }
            if (contents.loadState == PageLoadState.Idle) {
                // 비어 있을 때는 맨 위 '번호 담기' 줄 대신 가운데 버튼 하나로 담기를 안내한다.
                LottoResult(
                    figure = painterResource(UiRes.drawable.ic_clover),
                    title = stringResource(Res.string.empty_pension_lotto_title),
                    description = stringResource(Res.string.empty_pension_lotto_description),
                    buttonText = stringResource(Res.string.add_numbers),
                    onButtonClick = onAddClick,
                )
            }
        } else {
            LazyColumn(
                state = lazyListState,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!isDeleteMode) {
                    item(key = "add") { AddNumbersRow(onClick = onAddClick) }
                }

                items(contents.items.size) {
                    val pensionLotteryGetContent = contents.items[it]

                    LotteryCard(
                        modifier =
                            Modifier.padding(
                                horizontal = LottoSpacing.screenHorizontal,
                                vertical = LottoSpacing.sm,
                            ),
                        title = stringResource(Res.string.lotto_720_title),
                        subtitle =
                            lotteryRoundSubtitle(
                                round = pensionLotteryGetContent.round,
                                winningDate = pensionLotteryGetContent.winningDate,
                            ),
                    ) {
                        pensionLotteryGetContent.winningPensionLotteryNumbers?.let { winning ->
                            LottoNumberSection(label = stringResource(Res.string.winning_numbers_title)) {
                                LottoPensionBalls(
                                    group = winning.group.toString(),
                                    numbers =
                                        listOf(
                                            winning.firstNum,
                                            winning.secondNum,
                                            winning.thirdNum,
                                            winning.fourthNum,
                                            winning.fifthNum,
                                            winning.sixthNum,
                                        ).map { num -> num.toString() },
                                    size = SavedPensionBallSize,
                                )
                            }
                            Spacer(modifier = Modifier.height(LottoSpacing.base))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(LottoSpacing.base))
                        }

                        MyPensionLotteryNumber(
                            pensionLotteryNumbers = pensionLotteryGetContent.pensionLotteryNumbers,
                            checkWinningBonus = pensionLotteryGetContent.checkWinningBonus,
                            deletePensionLottery = deletePensionLottery,
                            isDeleteMode = isDeleteMode,
                            checkedPensionLottery = checkedPensionLottery,
                            round = pensionLotteryGetContent.round,
                        )
                    }
                }

                // 마지막 카드 아래 여유. iOS는 탭 바 밑으로 스크롤되므로 바 높이도 더한다.
                item {
                    Spacer(modifier = Modifier.height(LottoSpacing.base + LocalTabBarSpace.current))
                }
            }
        }
    }
}

@Composable
fun MyPensionLotteryNumber(
    round: Int,
    pensionLotteryNumbers: List<PensionLotteryNumbers>,
    deletePensionLottery: List<UserRoundId>,
    checkWinningBonus: Boolean,
    isDeleteMode: Boolean,
    checkedPensionLottery: (userRoundId: UserRoundId) -> Unit,
) {
    SavedNumberList(label = stringResource(Res.string.my_numbers_title)) {
        pensionLotteryNumbers.forEach { pensionLotteryNumber ->
            val userRounds = UserRoundId(round = round, id = pensionLotteryNumber.id)

            SavedNumberRow(
                rank = pensionLotteryNumber.rank,
                description =
                    pensionLotteryNumber.rank.title() + ", " + pensionLotteryNumber.group + "조, " +
                        listOf(
                            pensionLotteryNumber.firstNum,
                            pensionLotteryNumber.secondNum,
                            pensionLotteryNumber.thirdNum,
                            pensionLotteryNumber.fourthNum,
                            pensionLotteryNumber.fifthNum,
                            pensionLotteryNumber.sixthNum,
                        ).joinToString(" "),
                isDeleteMode = isDeleteMode,
                checked = deletePensionLottery.contains(userRounds),
                onCheckedChange = { checkedPensionLottery(userRounds) },
            ) {
                LottoGroupChip(
                    group = pensionLotteryNumber.group.toString(),
                    height = SavedPensionBallSize,
                )
                val numbers =
                    listOf(
                        pensionLotteryNumber.firstNum,
                        pensionLotteryNumber.secondNum,
                        pensionLotteryNumber.thirdNum,
                        pensionLotteryNumber.fourthNum,
                        pensionLotteryNumber.fifthNum,
                        pensionLotteryNumber.sixthNum,
                    ).map { it.toString() }

                // 360dp 기준 폭: 등수 52 + 4 + 조 칩 40 + 4 + (볼 26×6 + 간격 4×5) = 276dp.
                // 조 칩까지 들어가는 행이라 앱에서 가장 빠듯하다. 6/45 행의 절반인 4dp가 상한이다.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(LottoSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    numbers.forEachIndexed { index, title ->
                        // 조가 맞아야 번호도 의미가 있어서, 자리 인덱스는 조를 뺀 값으로 맞춘다.
                        MyPensionLotteryBall(
                            isSuccess =
                                checkWinningBonus ||
                                    pensionLotteryNumber.correctNumbers?.getOrNull(index + 1) == true,
                            lottoTitle = title,
                            index = index,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 저장한 번호 묶음. 라벨을 한 번만 두고 행을 쌓는다.
 *
 * 행 사이를 살짝 띄운다. 붙여 두면 삭제 모드에서 연달아 고른 줄들의 배경이 한 덩어리로 뭉쳐
 * 몇 줄을 골랐는지 세기 어렵다.
 */
@Composable
private fun SavedNumberList(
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
private fun SavedNumberRow(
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
private val SavedBallSize = 30.dp

/** 저장한 연금복권 볼 크기. 한 행에 조 칩 + 볼 여섯 개가 들어가야 해서 더 작다. */
private val SavedPensionBallSize = 26.dp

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
