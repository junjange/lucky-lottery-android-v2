package junjange.shared.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import junjange.core.ui.resources.Res
import junjange.core.ui.resources.ic_clover
import junjange.core.ui.resources.ic_home
import junjange.core.ui.resources.ic_settings
import junjange.core.ui.resources.tab_home
import junjange.core.ui.resources.tab_my_number
import junjange.core.ui.resources.tab_setting
import junjange.feature.home.HomeScreen
import junjange.feature.home.HomeViewModel
import junjange.feature.mynumber.MyNumberScreen
import junjange.feature.mynumber.MyNumberViewModel
import junjange.feature.notification.NotificationRoute
import junjange.feature.notification.NotificationViewModel
import junjange.feature.setting.SettingScreen
import junjange.feature.setting.SettingViewModel
import junjange.shared.di.lifecycleViewModel
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 앱의 첫 화면. 하단 탭(홈 / 내 번호 / 설정)을 그린다.
 *
 * 예전에는 랜덤 번호 탭에서 번호 생성 화면으로 넘어가는 경로가 있어 내비게이션 그래프를 두었다.
 * 그 기능이 번호 담기 화면의 '자동'으로 합쳐지면서 넘어갈 화면이 없어졌다.
 *
 * 별도 스플래시 화면을 두지 않고 바로 홈으로 간다. Android 12+ 시스템 스플래시(core-splashscreen)가
 * 앱 아이콘을 잠깐 보이고, 당첨번호는 홈의 스켈레톤이 받는다. 공식 가이드는 커스텀 스플래시를 없애라고 권한다.
 *
 * @param showsDeveloperTools 설정에 개발용 메뉴(더미 데이터 넣기)를 보일지. 디버그 빌드에서만 true.
 */
@Composable
fun LotteryNavHost(
    onLaunchQrScanner: (() -> Unit)? = null,
    showsDeveloperTools: Boolean = false,
) {
    MainTabs(showsDeveloperTools = showsDeveloperTools, onLaunchQrScanner = onLaunchQrScanner)
}

/**
 * 하단 탭.
 *
 * 아이콘은 고르든 안 고르든 채워진 모양 하나만 쓴다. 예전에는 안 고른 탭에 윤곽선 아이콘을
 * 썼는데, 색까지 흐린 회색이라 무엇인지 알아보기 어려웠다. 모양을 한 가지로 두고
 * 고른 탭만 브랜드 색으로 칠하면 지금 어디에 있는지가 색 하나로 분명해진다.
 */
private enum class Tab(
    val label: StringResource,
    val icon: DrawableResource,
) {
    HOME(Res.string.tab_home, Res.drawable.ic_home),
    MY_NUMBER(Res.string.tab_my_number, Res.drawable.ic_clover),
    SETTING(Res.string.tab_setting, Res.drawable.ic_settings),
}

/** 열거형은 KMP 공통 코드에서 자동 저장 대상이 아니라 이름 문자열로 저장한다. */
private val TabSaver: Saver<Tab, String> =
    Saver(
        save = { it.name },
        restore = { name -> Tab.entries.firstOrNull { it.name == name } },
    )

@Composable
private fun MainTabs(
    showsDeveloperTools: Boolean,
    onLaunchQrScanner: (() -> Unit)?,
) {
    var selectedTab by rememberSaveable(stateSaver = TabSaver) { mutableStateOf(Tab.HOME) }

    // 탭 바를 내려야 하는 화면이 떠 있는지. 삭제 모드에서는 하단에 삭제 버튼만 남아야 하고,
    // 번호를 담는 화면은 전체 화면이라 탭 바가 남아 있으면 아래가 두 겹이 되고
    // 고르던 중에 다른 탭으로 새어나갈 수 있다.
    var isChromeHidden by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AnimatedVisibility(
                visible = !isChromeHidden,
                // 아래로 미끄러져 나가면서 자리도 함께 접는다. 슬라이드만 주면 애니메이션이 끝나는
                // 순간 비어 있던 자리가 한 번에 사라져 위 콘텐츠가 툭 내려앉는다.
                enter = expandVertically() + slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }) + shrinkVertically(),
            ) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        val selected = selectedTab == tab
                        NavigationBarItem(
                            // 고르지 않은 탭도 검게 둔다. 기본값인 onSurfaceVariant(#6B7684)는
                            // 네잎클로버처럼 선이 얇은 아이콘에서 흐릿하게 뭉쳐 보인다.
                            colors =
                                NavigationBarItemDefaults.colors(
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurface,
                                ),
                            icon = {
                                Icon(
                                    painter = painterResource(tab.icon),
                                    contentDescription = stringResource(tab.label),
                                )
                            },
                            label = { Text(stringResource(tab.label)) },
                            selected = selected,
                            onClick = { selectedTab = tab },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier =
                androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            when (selectedTab) {
                Tab.HOME -> {
                    val qrScanAndOpen = junjange.feature.home.rememberQrScanAndOpen()
                    HomeScreen(
                        viewModel = lifecycleViewModel<HomeViewModel>(),
                        navigateToQRScanner = onLaunchQrScanner ?: qrScanAndOpen ?: {},
                    )
                }

                Tab.MY_NUMBER -> {
                    MyNumberScreen(
                        viewModel = lifecycleViewModel<MyNumberViewModel>(),
                        onChromeHidden = { isChromeHidden = it },
                    )
                }

                Tab.SETTING -> {
                    val settingActions = junjange.feature.setting.rememberSettingActions()
                    SettingScreen(
                        viewModel = lifecycleViewModel<SettingViewModel>(),
                        // 알림 권한 요청이 플랫폼마다 달라 셸이 래퍼를 넣어 준다.
                        notificationSection = {
                            NotificationRoute(viewModel = lifecycleViewModel<NotificationViewModel>())
                        },
                        onOpenUrl = settingActions.openUrl,
                        onOpenReview = settingActions.openReview,
                        versionName = settingActions.versionName,
                        showsDeveloperTools = showsDeveloperTools,
                    )
                }
            }
        }
    }
}
