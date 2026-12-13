package junjange.feature.notification

import junjange.core.domain.usecase.GetNotificationUseCase
import junjange.core.domain.usecase.PatchLotteryNotificationUseCase
import junjange.core.domain.usecase.PatchPensionLotteryNotificationUseCase
import junjange.core.ui.base.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class NotificationViewModel
    constructor(
        private val getNotificationUseCase: GetNotificationUseCase,
        private val patchLotteryNotificationUseCase: PatchLotteryNotificationUseCase,
        private val patchPensionLotteryNotificationUseCase: PatchPensionLotteryNotificationUseCase,
    ) : BaseViewModel() {
        private val _uiState = MutableStateFlow(NotificationState())
        val uiState: StateFlow<NotificationState> = _uiState.asStateFlow()

        init {
            loadNotification()
        }

        private fun loadNotification() {
            launch {
                getNotificationUseCase().onSuccess { notification ->
                    _uiState.update { state ->
                        state.copy(
                            isLottoNotificationAvailable = notification.lotteryNotification,
                            isPensionLottoNotificationAvailable = notification.pensionLotteryNotification,
                        )
                    }
                }
            }
        }

        /**
         * 스위치를 누르면 화면부터 바꾸고 저장한다. 저장에 실패하면 원래대로 돌린다.
         * 저장이 끝난 뒤에 화면을 바꾸면 그 사이 스위치가 바라는 값과 상태가 어긋나 튈 수 있다.
         */
        fun setLottoNotification(enabled: Boolean) {
            showLottoNotification(enabled)
            launch {
                patchLotteryNotificationUseCase(enabled).onFailure { showLottoNotification(!enabled) }
            }
        }

        fun setPensionLottoNotification(enabled: Boolean) {
            showPensionLottoNotification(enabled)
            launch {
                patchPensionLotteryNotificationUseCase(enabled).onFailure { showPensionLottoNotification(!enabled) }
            }
        }

        /** 저장하지 않고 화면만 바꾼다. 권한을 묻는 동안 켜 두었다가, 거부되면 끈다. */
        fun showLottoNotification(isOn: Boolean) {
            _uiState.update { it.copy(isLottoNotificationAvailable = isOn) }
        }

        fun showPensionLottoNotification(isOn: Boolean) {
            _uiState.update { it.copy(isPensionLottoNotificationAvailable = isOn) }
        }
    }
