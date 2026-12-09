package junjange.shared.di

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import org.koin.core.parameter.ParametersDefinition
import org.koin.mp.KoinPlatform

/**
 * Koin이 만든 ViewModel을 지금 화면의 ViewModelStore에 넣는다.
 *
 * 예전에는 `koinInject()`로 받아서 ViewModel이 어떤 생명주기에도 묶이지 않았다. 화면을 떠나도
 * `onCleared`가 불리지 않아 `viewModelScope`가 취소되지 않았고, Android에서는 다크 모드/글꼴 크기
 * 변경처럼 구성이 바뀔 때마다 새로 만들어져 홈은 네트워크를 다시 부르고 랜덤 생성 화면은 만든 번호를 잃었다.
 *
 * Android는 내비게이션의 back stack entry, iOS는 화면 컨트롤러마다 두는 store(IosShell)가 주인이다.
 *
 * koin-compose-viewmodel(`koinViewModel`)을 쓰지 않는다. 그 라이브러리가 끌어오는 lifecycle 버전이
 * Compose Multiplatform에 들어 있는 것과 달라 iOS 링크가 깨진 적이 있다. 여기서는 CMP가 이미 가진
 * `viewModel {}`만 쓴다.
 *
 * @param key 같은 화면에서 같은 타입을 둘 이상 둘 때(예: 복권 종류별 랜덤 생성) 구분한다.
 */
@Composable
inline fun <reified VM : ViewModel> lifecycleViewModel(
    key: String? = null,
    noinline parameters: ParametersDefinition? = null,
): VM = viewModel(key = key) { KoinPlatform.getKoin().get<VM>(parameters = parameters) }
