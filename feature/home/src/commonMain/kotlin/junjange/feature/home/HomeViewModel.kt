package junjange.feature.home

import junjange.core.domain.rule.DrawSchedule
import junjange.core.domain.usecase.GetLotteryRoundUseCase
import junjange.core.domain.usecase.GetLotteryUseCase
import junjange.core.domain.usecase.GetPensionLotteryRoundUseCase
import junjange.core.domain.usecase.GetPensionLotteryUseCase
import junjange.core.ui.base.BaseViewModel
import junjange.feature.home.HomeContract.Effect
import junjange.feature.home.HomeContract.Event
import junjange.feature.home.HomeContract.State
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

class HomeViewModel(
    private val getLotteryRoundUseCase: GetLotteryRoundUseCase,
    private val getPensionLotteryRoundUseCase: GetPensionLotteryRoundUseCase,
    private val getLotteryUseCase: GetLotteryUseCase,
    private val getPensionLotteryUseCase: GetPensionLotteryUseCase,
) : BaseViewModel() {
    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effect = Channel<Effect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var requestedLotteryRound: Int? = null
    private var requestedPensionRound: Int? = null
    private var lotteryJob: Job? = null
    private var pensionJob: Job? = null

    init {
        refreshLottery()
    }

    fun event(event: Event) {
        when (event) {
            is Event.Refresh -> refreshLottery()
            is Event.RefreshIfStale -> refreshIfStale()
            is Event.ChangeLottery -> changeLottery(offset = event.offset)
            is Event.ChangePensionLottery -> changePensionLottery(offset = event.offset)
        }
    }

    /**
     * 화면이 오래 살아 있는 동안(Android는 Activity, iOS는 탭 화면) 추첨이 지나면 홈이 지난 회차를 계속
     * 보여 줬다. 날짜로 계산한 최신 추첨 회차가 지금 아는 것보다 크면 다시 불러온다. 결과 발표가 늦으면
     * 다음에 돌아올 때 다시 확인한다.
     */
    private fun refreshIfStale() {
        if (state.value.isLoading) return
        val latestLotto = DrawSchedule.nextLottoRound() - 1
        val latestPension = DrawSchedule.nextPensionRound() - 1
        if (state.value.latestLotteryRound < latestLotto || state.value.latestPensionLotteryRound < latestPension) {
            refreshLottery()
        }
    }

    private fun refreshLottery() {
        launch {
            loading(true)
            setError(false)
            _state.update { it.copy(isLotteryFailed = false, isPensionFailed = false) }
            val lotteryDeferred = async { fetchLatestLotteryRound() }
            val pensionDeferred = async { fetchLatestPensionLotteryRound() }

            val results = awaitAll(lotteryDeferred, pensionDeferred)
            // 둘 다 실패면 전체 오류 화면, 하나만 실패면 그 카드만 '다시 시도'를 보인다.
            // 예전에는 하나만 실패하면 그 카드가 스켈레톤으로 계속 남고 안내가 없었다.
            val hasError = results.all { !it }
            _state.update { it.copy(isLotteryFailed = !results[0], isPensionFailed = !results[1]) }

            loading(false)
            setError(hasError)
        }
    }

    private suspend fun fetchLatestLotteryRound(): Boolean {
        val round = getLotteryRoundUseCase().getOrNull() ?: return false
        _state.update { it.copy(latestLotteryRound = round) }
        return fetchLotteryNumbers(round)
    }

    private suspend fun fetchLatestPensionLotteryRound(): Boolean {
        val round = getPensionLotteryRoundUseCase().getOrNull() ?: return false
        _state.update { it.copy(latestPensionLotteryRound = round) }
        return fetchPensionLotteryNumbers(round)
    }

    /**
     * @param notifyFailure 실패를 토스트로 알릴지. 회차를 넘길 때만 알린다. 새로고침 실패는 카드의 '다시 시도'나
     *   오류 화면이 알리므로, 예전처럼 "이 회차 번호를 찾지 못했어요"를 겹쳐 띄우지 않는다.
     */
    private suspend fun fetchLotteryNumbers(
        round: Int,
        notifyFailure: Boolean = false,
    ): Boolean =
        getLotteryUseCase(round)
            .onSuccess { numbers ->
                _state.update {
                    it.copy(
                        lotteryNumbers = numbers,
                        lotteryRound = round,
                    )
                }
            }.onFailure {
                if (notifyFailure) _effect.send(Effect.ShowMessage(HomeMessage.LOTTO_NUMBER_NOT_FOUND))
            }.isSuccess

    private suspend fun fetchPensionLotteryNumbers(
        round: Int,
        notifyFailure: Boolean = false,
    ): Boolean =
        getPensionLotteryUseCase(round)
            .onSuccess { numbers ->
                _state.update {
                    it.copy(
                        pensionLotteryHome = numbers,
                        pensionLotteryRound = round,
                    )
                }
            }.onFailure {
                if (notifyFailure) _effect.send(Effect.ShowMessage(HomeMessage.PENSION_NUMBER_NOT_FOUND))
            }.isSuccess

    /**
     * 회차 이동. 응답을 기다리지 않고 연달아 눌러도 누른 만큼 이동하도록, 요청한 회차를 따로 들고
     * 이전 요청은 취소한다. 예전에는 응답 전의 회차에서 다시 계산해 같은 회차를 두 번 부르거나,
     * 응답 순서가 뒤바뀌면 마지막에 누른 것과 다른 회차가 남았다.
     */
    private fun changeLottery(offset: Int) {
        val from = requestedLotteryRound ?: state.value.lotteryRound
        val target = (from + offset).coerceIn(1, state.value.latestLotteryRound.coerceAtLeast(1))
        if (target == from) return
        requestedLotteryRound = target
        lotteryJob?.cancel()
        lotteryJob =
            launch {
                fetchLotteryNumbers(target, notifyFailure = true)
                requestedLotteryRound = null
            }
    }

    private fun changePensionLottery(offset: Int) {
        val from = requestedPensionRound ?: state.value.pensionLotteryRound
        val target = (from + offset).coerceIn(1, state.value.latestPensionLotteryRound.coerceAtLeast(1))
        if (target == from) return
        requestedPensionRound = target
        pensionJob?.cancel()
        pensionJob =
            launch {
                fetchPensionLotteryNumbers(target, notifyFailure = true)
                requestedPensionRound = null
            }
    }

    private fun loading(isLoading: Boolean) {
        _state.update { state ->
            state.copy(isLoading = isLoading)
        }
    }

    private fun setError(isError: Boolean) {
        _state.update { state ->
            state.copy(isError = isError)
        }
    }
}
