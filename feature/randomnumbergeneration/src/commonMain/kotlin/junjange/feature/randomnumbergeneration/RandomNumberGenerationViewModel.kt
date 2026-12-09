package junjange.feature.randomnumbergeneration

import androidx.lifecycle.SavedStateHandle
import junjange.core.domain.model.LottoType
import junjange.core.domain.usecase.GetLotteryRandomUseCase
import junjange.core.domain.usecase.GetPensionLotteryRandomUseCase
import junjange.core.domain.usecase.InsertLotteryUseCase
import junjange.core.domain.usecase.InsertPensionLotteryUseCase
import junjange.core.ui.base.BaseViewModel
import junjange.feature.randomnumbergeneration.RandomNumberGenerationContract.Effect
import junjange.feature.randomnumbergeneration.RandomNumberGenerationContract.Event
import junjange.feature.randomnumbergeneration.RandomNumberGenerationContract.State
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

class RandomNumberGenerationViewModel
    constructor(
        savedStateHandle: SavedStateHandle,
        private val getLotteryRandomUseCase: GetLotteryRandomUseCase,
        private val insertLotteryUseCase: InsertLotteryUseCase,
        private val getPensionLotteryRandomUseCase: GetPensionLotteryRandomUseCase,
        private val insertPensionLotteryUseCase: InsertPensionLotteryUseCase,
    ) : BaseViewModel() {
        private val _state = MutableStateFlow(State())
        val state: StateFlow<State> = _state.asStateFlow()

        private val _effect = Channel<Effect>(Channel.BUFFERED)
        val effect = _effect.receiveAsFlow()

        private var generatingJob: Job? = null

        init {
            val lottoType =
                savedStateHandle.get<String>("lottoType") ?: finish()

            _state.update { state ->
                state.copy(isLotto645 = lottoType == LottoType.LOTTO645.name)
            }
        }

        fun event(event: Event) {
            when (event) {
                is Event.Back -> finish()
                is Event.GenerateRandomLottery -> generateRandomLottery()
                is Event.GenerateRandomPensionLottery -> generateRandomPensionLottery()
                is Event.SaveLottery -> postLotterySave()
                is Event.SavePensionLottery -> postPensionLotterySave()
            }
        }

        private fun finish() {
            launch {
                _effect.send(Effect.Finish)
            }
        }

        /**
         * 번호가 여섯 번 바뀌며 굴러가다 멈춘다(약 3초). 도는 동안에는 저장과 다시 만들기를 막는다.
         * 예전에는 도는 중에 다시 누르면 두 줄이 동시에 돌아, 먼저 끝난 쪽이 저장을 켜는 바람에
         * 화면에서 아직 바뀌고 있는 번호가 저장될 수 있었다.
         */
        private fun generateRandomLottery() {
            startGenerating { getLotteryRandomUseCase().map { _state.update { s -> s.copy(lotteryRandomNumbers = it) } } }
        }

        private fun generateRandomPensionLottery() {
            startGenerating { getPensionLotteryRandomUseCase().map { _state.update { s -> s.copy(pensionLotteryRandom = it) } } }
        }

        private fun startGenerating(rollOnce: suspend () -> Result<Unit>) {
            if (generatingJob?.isActive == true) return
            _state.update { it.copy(isGenerating = true, saveIsEnabled = false) }
            generatingJob =
                launch {
                    try {
                        repeat(ROLL_COUNT) {
                            if (rollOnce().isFailure) {
                                _effect.send(Effect.ShowMessage(RandomNumberGenerationMessage.GENERATE_FAILED))
                                return@launch
                            }
                            delay(ROLL_INTERVAL_MILLIS)
                        }
                        _state.update { it.copy(saveIsEnabled = true) }
                    } finally {
                        _state.update { it.copy(isGenerating = false) }
                    }
                }
        }

        private fun postLotterySave() {
            val numbers = _state.value.lotteryRandomNumbers ?: return
            save(RandomNumberGenerationMessage.LOTTERY_NUMBER_SAVED) {
                insertLotteryUseCase(
                    firstNum = numbers.firstNum,
                    secondNum = numbers.secondNum,
                    thirdNum = numbers.thirdNum,
                    fourthNum = numbers.fourthNum,
                    fifthNum = numbers.fifthNum,
                    sixthNum = numbers.sixthNum,
                )
            }
        }

        private fun postPensionLotterySave() {
            val numbers = _state.value.pensionLotteryRandom ?: return
            save(RandomNumberGenerationMessage.PENSION_LOTTERY_SAVED) {
                insertPensionLotteryUseCase(
                    group = numbers.pensionGroup,
                    firstNum = numbers.pensionFirstNum,
                    secondNum = numbers.pensionSecondNum,
                    thirdNum = numbers.pensionThirdNum,
                    fourthNum = numbers.pensionFourthNum,
                    fifthNum = numbers.pensionFifthNum,
                    sixthNum = numbers.pensionSixthNum,
                )
            }
        }

        /**
         * 저장을 누르는 순간 버튼을 끈다. 예전에는 저장 뒤에도 켜져 있어 두 번 누르면 같은 번호가
         * 두 줄 들어갔다. 실패하면 다시 켜서 재시도할 수 있게 한다.
         */
        private fun save(
            savedMessage: RandomNumberGenerationMessage,
            insert: suspend () -> Result<*>,
        ) {
            if (!_state.value.saveIsEnabled) return
            _state.update { it.copy(saveIsEnabled = false) }
            launch {
                insert()
                    .onSuccess { _effect.send(Effect.ShowMessage(savedMessage)) }
                    .onFailure {
                        _state.update { it.copy(saveIsEnabled = true) }
                        _effect.send(Effect.ShowMessage(RandomNumberGenerationMessage.SAVE_FAILED))
                    }
            }
        }

        private companion object {
            const val ROLL_COUNT = 6
            const val ROLL_INTERVAL_MILLIS = 500L
        }
    }
