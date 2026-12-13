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
import junjange.feature.mynumber.resources.saved_pension_description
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
                    stringResource(
                        Res.string.saved_pension_description,
                        pensionLotteryNumber.rank.title(),
                        pensionLotteryNumber.group.toString(),
                        listOf(
                            pensionLotteryNumber.firstNum,
                            pensionLotteryNumber.secondNum,
                            pensionLotteryNumber.thirdNum,
                            pensionLotteryNumber.fourthNum,
                            pensionLotteryNumber.fifthNum,
                            pensionLotteryNumber.sixthNum,
                        ).joinToString(" "),
                    ),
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
