package junjange.feature.setting

import junjange.core.domain.model.ThemeMode
import junjange.core.domain.usecase.GetThemeModeUseCase
import junjange.core.domain.usecase.InsertDummyDataUseCase
import junjange.core.domain.usecase.SaveThemeModeUseCase
import junjange.core.ui.base.BaseViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class SettingViewModel(
    private val insertDummyDataUseCase: InsertDummyDataUseCase,
    getThemeModeUseCase: GetThemeModeUseCase,
    private val saveThemeModeUseCase: SaveThemeModeUseCase,
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(SettingState())
    val uiState: StateFlow<SettingState> = _uiState.asStateFlow()

    private val _effect = Channel<SettingEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    /** 설정 > 화면 테마. 고르면 바로 모든 화면이 바뀐다(LottoThemeMode가 같은 값을 따른다). */
    val themeMode: StateFlow<ThemeMode> = getThemeModeUseCase()

    fun onPickedThemeMode(mode: ThemeMode) {
        launch { saveThemeModeUseCase(mode) }
    }

    fun onClickedReview() {
        launch {
            _effect.send(SettingEffect.NavigateToReview)
        }
    }

    /** 개발용(디버그 빌드에서만 보이는 메뉴). 저장된 내 번호를 예시 번호로 바꾼다. */
    fun onClickedInsertDummyData() {
        launch {
            val result = insertDummyDataUseCase()
            _effect.send(SettingEffect.DummyDataInserted(success = result.isSuccess))
        }
    }

    fun onClickedPrivacyPolicy() {
        launch {
            _effect.send(SettingEffect.NavigateToPrivacyPolicy)
        }
    }
}
