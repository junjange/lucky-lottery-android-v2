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
import junjange.core.designsystem.components.ErrorRetryScreen
import junjange.core.designsystem.components.LottoFloatingActionButton
import junjange.core.designsystem.components.LottoToastHost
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
import junjange.feature.home.resources.error_network_description
import junjange.feature.home.resources.error_network_title
import junjange.feature.home.resources.home_top_bar_title
import junjange.feature.home.resources.ic_qr_code
import junjange.feature.home.resources.lotto_number_not_found_message
import junjange.feature.home.resources.pension_number_not_found_message
import junjange.feature.home.resources.qr_scan_description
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
        floatingActionButton = {
            // 색은 테마의 primaryContainer가 이미 브랜드 그린이라 따로 지정하지 않는다.
            // iOS 탭 바 밑에 깔리지 않게 바 높이만큼 띄운다.
            LottoFloatingActionButton(
                onClick = navigateToQRScanner,
                modifier = Modifier.padding(bottom = LocalTabBarSpace.current),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_qr_code),
                    contentDescription = stringResource(Res.string.qr_scan_description),
                )
            }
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
                ErrorRetryScreen(
                    title = stringResource(Res.string.error_network_title),
                    description = stringResource(Res.string.error_network_description),
                    onRetry = {
                        viewModel.event(Event.Refresh)
                    },
                )
                return@PullToRefreshBox
            }

            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                LottoLargeTitle(title = stringResource(Res.string.home_top_bar_title))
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
                // FAB와 하단 탭에 마지막 카드가 가리지 않을 만큼의 여유.
                // iOS는 탭 바 밑으로 스크롤되므로 바 높이도 스크롤 안쪽에 더한다.
                Spacer(modifier = Modifier.height(LottoSpacing.xxxl * 2 + LocalTabBarSpace.current))
            }
            // 큰 제목이 스크롤되어 상태 바 시계와 겹치지 않게 덮는다.
            StatusBarFade(modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}
