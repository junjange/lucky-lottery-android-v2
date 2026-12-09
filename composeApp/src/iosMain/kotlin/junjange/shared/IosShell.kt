package junjange.shared

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import junjange.core.designsystem.components.LocalSystemTopBar
import junjange.core.designsystem.components.SystemTopBar
import junjange.core.designsystem.theme.LottoTheme
import junjange.core.domain.model.LottoType
import junjange.core.ui.component.EdgeFade
import junjange.core.ui.component.LocalTabBarSpace
import junjange.core.ui.component.LottoNumberEntry
import junjange.core.ui.component.PensionLotteryNumberEntry
import junjange.core.ui.image.configureImageLoader
import junjange.feature.home.HomeScreen
import junjange.feature.home.HomeViewModel
import junjange.feature.home.rememberQrScanAndOpen
import junjange.feature.mynumber.MyNumberScreen
import junjange.feature.mynumber.MyNumberViewModel
import junjange.feature.notification.NotificationRoute
import junjange.feature.notification.NotificationViewModel
import junjange.feature.randomnumber.RandomNumberScreen
import junjange.feature.randomnumber.RandomNumberViewModel
import junjange.feature.randomnumbergeneration.RandomNumberGenerationScreen
import junjange.feature.randomnumbergeneration.RandomNumberGenerationViewModel
import junjange.feature.setting.SettingScreen
import junjange.feature.setting.SettingViewModel
import junjange.feature.setting.rememberSettingActions
import junjange.feature.splash.SplashScreen
import junjange.feature.splash.SplashViewModel
import junjange.shared.di.lifecycleViewModel
import org.koin.core.parameter.parametersOf
import platform.UIKit.UIViewController
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

// iOS SwiftUI 셸(TabView/NavigationStack, Liquid Glass)이 embed하는 화면 단위
// ComposeUIViewController 팩토리. 탭/내비게이션 셸은 Swift가 담당하고,
// 콘텐츠는 commonMain의 Compose 화면을 그대로 사용한다.

/**
 * 화면 하나를 담는 컨트롤러. 테마와 ViewModel 저장소를 씌운다.
 *
 * @param isTab 탭 화면인지. 탭 화면은 SwiftUI 탭 바 밑까지 그리고, 바 높이를 [LocalTabBarSpace]로 넘겨
 *   스크롤 안쪽 여백으로 쓰게 한다(템플릿 docs/DESIGN.md 4장 iOS). 예전에는 화면 전체를 바 높이만큼
 *   줄여서 내용이 바 위에서 뚝 끊겼다. 탭 밖 화면(랜덤 생성)은 아래 버튼이 직접 안전 영역을 비운다.
 */
private fun themed(
    isTab: Boolean = true,
    content: @Composable () -> Unit,
): UIViewController =
    ComposeUIViewController {
        remember {
            configureImageLoader()
            Unit
        }
        ScreenViewModelStore {
            LottoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (isTab) {
                        // 탭 바가 숨으면(내 번호 삭제 모드) 안전 영역이 홈 인디케이터만큼으로 줄어 함께 바뀐다.
                        val tabBarSpace = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
                        CompositionLocalProvider(LocalTabBarSpace provides tabBarSpace) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                content()
                                // 탭 바 자리에 바탕색 그라데이션. UIKit이 자기 스크롤 뷰에만 주는
                                // scroll edge effect를 흉내 낸다.
                                EdgeFade(
                                    height = tabBarSpace,
                                    fromTop = false,
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                )
                            }
                        }
                    } else {
                        content()
                    }
                }
            }
        }
    }

/**
 * 화면 컨트롤러마다 ViewModel 저장소를 하나 둔다. 컨트롤러의 컴포지션이 사라질 때 비워서
 * ViewModel의 `onCleared`(= viewModelScope 취소)가 불리게 한다. Compose Multiplatform이 기본으로
 * 주는 주인에 기대지 않고 직접 두어, 언제 비워지는지를 이 파일에서 바로 읽을 수 있게 했다.
 */
@Composable
private fun ScreenViewModelStore(content: @Composable () -> Unit) {
    val owner =
        remember {
            object : ViewModelStoreOwner {
                override val viewModelStore = ViewModelStore()
            }
        }
    DisposableEffect(owner) {
        onDispose { owner.viewModelStore.clear() }
    }
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner, content = content)
}

fun splashViewController(onFinished: () -> Unit): UIViewController =
    themed(isTab = false) {
        SplashScreen(
            viewModel = lifecycleViewModel<SplashViewModel>(),
            navigateToMain = onFinished,
        )
    }

fun homeViewController(): UIViewController =
    themed {
        val qrScanAndOpen = rememberQrScanAndOpen()
        HomeScreen(
            viewModel = lifecycleViewModel<HomeViewModel>(),
            navigateToQRScanner = qrScanAndOpen ?: {},
        )
    }

/**
 * @param onChromeHidden 탭 바를 내려야 하는 상태인지. 삭제할 번호를 고르는 중일 때 true가 온다.
 * @param openEntry 번호 담기 화면을 띄운다. 셸(Swift)이 시스템 전체 화면으로 띄우고 [numberEntryViewController]를
 *   담는다. 담은 번호는 함께 넘긴 콜백으로 이 화면의 ViewModel에 돌아온다.
 */
fun myNumberViewController(
    initialPage: Int,
    onChromeHidden: (Boolean) -> Unit,
    openEntry: (lottoType: String, onSubmit: (List<List<String>>) -> Unit) -> Unit,
): UIViewController =
    themed {
        MyNumberScreen(
            viewModel = lifecycleViewModel<MyNumberViewModel>(),
            initialPage = initialPage,
            onChromeHidden = onChromeHidden,
            openEntry = { type, onSubmit -> openEntry(type.name, onSubmit) },
        )
    }

/**
 * 번호 담기 화면. 상단 바는 Swift의 시스템 내비게이션 바다([topBar]가 제목과 '생성' 버튼을 받는다).
 */
fun numberEntryViewController(
    lottoType: String,
    topBar: SystemTopBar,
    onClose: () -> Unit,
    onSubmit: (List<List<String>>) -> Unit,
): UIViewController =
    themed(isTab = false) {
        CompositionLocalProvider(LocalSystemTopBar provides topBar) {
            if (lottoType == LottoType.LOTTO645.name) {
                LottoNumberEntry(onClose = onClose, onSubmit = onSubmit)
            } else {
                PensionLotteryNumberEntry(onClose = onClose, onSubmit = onSubmit)
            }
        }
    }

fun randomNumberViewController(navigateToGeneration: (String) -> Unit): UIViewController =
    themed {
        RandomNumberScreen(
            viewModel = viewModel { RandomNumberViewModel() },
            navigateRandomNumberGeneration = { lottoType: LottoType -> navigateToGeneration(lottoType.name) },
        )
    }

/** 상단 바는 Swift의 시스템 내비게이션 바다(뒤로 버튼/스와이프는 시스템, [topBar]가 제목과 '저장'을 받는다). */
fun randomNumberGenerationViewController(
    lottoType: String,
    topBar: SystemTopBar,
    navigateToMyNumber: (String) -> Unit,
    onBack: () -> Unit,
): UIViewController =
    themed(isTab = false) {
        CompositionLocalProvider(LocalSystemTopBar provides topBar) {
            RandomNumberGenerationScreen(
                viewModel = lifecycleViewModel<RandomNumberGenerationViewModel>(key = lottoType) { parametersOf(lottoType) },
                navigateToMain = navigateToMyNumber,
                onBack = onBack,
            )
        }
    }

fun settingViewController(): UIViewController =
    themed {
        val settingActions = rememberSettingActions()
        SettingScreen(
            viewModel = lifecycleViewModel<SettingViewModel>(),
            // 알림 권한 요청이 플랫폼마다 달라 셸이 래퍼를 넣어 준다.
            notificationSection = {
                NotificationRoute(viewModel = lifecycleViewModel<NotificationViewModel>())
            },
            onOpenUrl = settingActions.openUrl,
            onOpenReview = settingActions.openReview,
            versionName = settingActions.versionName,
            showsDeveloperTools = isDebugBuild,
        )
    }

@OptIn(ExperimentalNativeApi::class)
private val isDebugBuild: Boolean = Platform.isDebugBinary
