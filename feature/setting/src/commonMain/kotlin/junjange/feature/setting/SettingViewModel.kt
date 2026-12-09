package junjange.feature.setting

import junjange.core.domain.usecase.InsertDummyDataUseCase
import junjange.core.ui.base.BaseViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class SettingViewModel(
    private val insertDummyDataUseCase: InsertDummyDataUseCase,
) : BaseViewModel() {
    private val _uiState = MutableStateFlow(SettingState())
    val uiState: StateFlow<SettingState> = _uiState.asStateFlow()

    private val _effect = Channel<SettingEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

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
