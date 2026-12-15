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
 * 복권 종류 선택.
 *
 * 밑줄 탭 대신 세그먼트 컨트롤을 쓴다. 종류가 둘뿐이고 서로 배타적인 선택이라
 * 두 칸이 한눈에 다 보이는 편이 지금 무엇을 보고 있는지 읽기 쉽다.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LotteryTypeTabs(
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
internal fun DeleteModeTopBar(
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
internal fun DeleteModeBottomBar(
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
internal fun LazyListState.OnLoadMore(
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
