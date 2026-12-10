package junjange.feature.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import junjange.core.designsystem.components.ErrorRetryScreen
import junjange.core.designsystem.components.LottoToastHost
import junjange.core.designsystem.components.LottoWeakButton
import junjange.core.designsystem.components.showToast
import junjange.core.designsystem.theme.LottoSpacing
import junjange.core.ui.component.LocalTabBarSpace
import junjange.core.ui.component.LottoContent
import junjange.core.ui.component.LottoLargeTitle
import junjange.core.ui.component.StatusBarFade
import junjange.core.ui.platform.PlatformAdBanner
import junjange.feature.home.HomeContract.Effect
import junjange.feature.home.HomeContract.Event
import junjange.feature.home.resources.Res
import junjange.feature.home.resources.home_top_bar_title
import junjange.feature.home.resources.ic_qr_code
import junjange.feature.home.resources.lotto_number_not_found_message
import junjange.feature.home.resources.pension_number_not_found_message
import junjange.feature.home.resources.qr_check
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    navigateToQRScanner: () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val refreshState = rememberPullToRefreshState()
    val snackbarHostState = remember { SnackbarHostState() }

    val lottoNotFound = stringResource(Res.string.lotto_number_not_found_message)
    val pensionNotFound = stringResource(Res.string.pension_number_not_found_message)

    // 화면이 다시 보일 때 새 추첨이 지났으면 다시 불러온다.
    LifecycleResumeEffect(Unit) {
        viewModel.event(Event.RefreshIfStale)
        onPauseOrDispose {}
    }

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is Effect.ShowMessage -> {
                    val message =
                        when (effect.message) {
                            HomeMessage.LOTTO_NUMBER_NOT_FOUND -> lottoNotFound
                            HomeMessage.PENSION_NUMBER_NOT_FOUND -> pensionNotFound
                        }
                    snackbarHostState.showToast(message, isError = true)
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            LottoToastHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = LocalTabBarSpace.current),
            )
        },
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = {
                viewModel.event(Event.Refresh)
            },
            state = refreshState,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            indicator = {
                Indicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = state.isLoading,
                    state = refreshState,
                )
            },
        ) {
            if (state.isError) {
                ErrorRetryScreen(onRetry = { viewModel.event(Event.Refresh) })
                return@PullToRefreshBox
            }

            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                // QR 확인은 화면 위에 떠 있는 버튼(FAB) 대신 제목 오른쪽에 둔다. 떠 있는 버튼은
                // 스크롤할 때 카드 위를 가렸다.
                LottoLargeTitle(
                    title = stringResource(Res.string.home_top_bar_title),
                    trailing = {
                        LottoWeakButton(
                            text = stringResource(Res.string.qr_check),
                            icon = painterResource(Res.drawable.ic_qr_code),
                            onClick = navigateToQRScanner,
                        )
                    },
                )
                PlatformAdBanner(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(LottoSpacing.base))
                LottoContent(
                    lotteryNumbers = state.lotteryNumbers,
                    pensionLotteryHome = state.pensionLotteryHome,
                    changeLottery = { offset ->
                        viewModel.event(Event.ChangeLottery(offset = offset))
                    },
                    changePensionLottery = { offset ->
                        viewModel.event(Event.ChangePensionLottery(offset = offset))
                    },
                    canGoPreviousLottery = state.canGoPreviousLottery,
                    canGoNextLottery = state.canGoNextLottery,
                    canGoPreviousPension = state.canGoPreviousPension,
                    canGoNextPension = state.canGoNextPension,
                    isLotteryFailed = state.isLotteryFailed,
                    isPensionFailed = state.isPensionFailed,
                    onRetry = { viewModel.event(Event.Refresh) },
                )
                // 마지막 카드 아래 여유. iOS는 탭 바 밑으로 스크롤되므로 바 높이도 스크롤 안쪽에 더한다.
                Spacer(modifier = Modifier.height(LottoSpacing.base + LocalTabBarSpace.current))
            }
            // 큰 제목이 스크롤되어 상태 바 시계와 겹치지 않게 덮는다.
            StatusBarFade(modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}
