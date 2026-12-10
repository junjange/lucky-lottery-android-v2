package junjange.feature.mynumber

import junjange.core.domain.usecase.DeleteAllLotteryUseCase
import junjange.core.domain.usecase.DeleteAllPensionLotteryUseCase
import junjange.core.domain.usecase.DeleteLotteryByRoundAndIdUseCase
import junjange.core.domain.usecase.DeletePensionLotteryByRoundAndIdUseCase
import junjange.core.domain.usecase.InsertLotteryUseCase
import junjange.core.domain.usecase.InsertPensionLotteryUseCase
import junjange.core.domain.usecase.LoadLotteryRoundsUseCase
import junjange.core.domain.usecase.LoadPensionLotteryRoundsUseCase
import junjange.core.ocr.service.OcrService
import junjange.core.ui.base.BaseViewModel
import junjange.feature.mynumber.MyNumberContract.Effect
import junjange.feature.mynumber.MyNumberContract.Effect.NavigateToGallery
import junjange.feature.mynumber.MyNumberContract.Event
import junjange.feature.mynumber.MyNumberContract.PageLoadState
import junjange.feature.mynumber.MyNumberContract.PagedContent
import junjange.feature.mynumber.MyNumberContract.State
import junjange.feature.mynumber.MyNumberContract.UserRoundId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

class MyNumberViewModel
    constructor(
        private val ocrService: OcrService,
        private val insertLotteryUseCase: InsertLotteryUseCase,
        private val loadLotteryRoundsUseCase: LoadLotteryRoundsUseCase,
        private val insertPensionLotteryUseCase: InsertPensionLotteryUseCase,
        private val loadPensionLotteryRoundsUseCase: LoadPensionLotteryRoundsUseCase,
        private val deleteLotteryByRoundAndIdUseCase: DeleteLotteryByRoundAndIdUseCase,
        private val deletePensionLotteryByRoundAndIdUseCase: DeletePensionLotteryByRoundAndIdUseCase,
        private val deleteAllLotteryUseCase: DeleteAllLotteryUseCase,
        private val deleteAllPensionLotteryUseCase: DeleteAllPensionLotteryUseCase,
    ) : BaseViewModel() {
        private val _state = MutableStateFlow(State())
        val state: StateFlow<State> = _state.asStateFlow()

        private val _effect = Channel<Effect>(Channel.BUFFERED)
        val effect = _effect.receiveAsFlow()

        private var lotteryPage = 0
        private var pensionLotteryPage = 0

        // 진행 중인 불러오기. 새로 고칠 때 앞의 것을 취소해, 두 요청이 겹쳐 페이지 번호가 두 번 오르지 않게 한다.
        // 처음 불러오기는 화면이 보일 때(LifecycleResumeEffect의 Refresh) 한 번만 한다. 예전에는 init에서도
        // 불러와 처음 열 때 두 요청이 겹쳤고, 페이지 번호가 2로 뛰어 11~20번째 회차가 빠질 수 있었다.
        private var lotteryJob: Job? = null
        private var pensionLotteryJob: Job? = null

        fun event(event: Event) {
            when (event) {
                is Event.PickedImage -> onPickedImage()
                is Event.RefreshLottery -> loadLottery(refresh = true)
                is Event.RefreshPensionLottery -> loadPensionLottery(refresh = true)
                is Event.LoadMoreLottery -> loadLottery(refresh = false)
                is Event.LoadMorePensionLottery -> loadPensionLottery(refresh = false)
                is Event.InsertLotteries -> insertLotteries(lotteries = event.lotteries)
                is Event.InsertPensionLotteries -> insertPensionLotteries(pensionLotteries = event.pensionLotteries)
                is Event.LottoTextOfImage -> getLottoTextOfImage(imagePath = event.imagePath)
                is Event.PensionLottoTextOfImage -> getPensionLottoTextOfImage(imagePath = event.imagePath)
                is Event.DeleteLottery -> deleteLottery(userRoundIds = event.userRoundIds)
                is Event.DeletePensionLottery -> deletePensionLottery(userRoundIds = event.userRoundIds)
                is Event.DeleteAllLottery -> deleteAllLottery()
                is Event.DeleteAllPensionLottery -> deleteAllPensionLottery()
                is Event.ShowDialog -> showDialog(isDialogShowing = event.isDialogShowing)
            }
        }

        private fun showDialog(isDialogShowing: Boolean) {
            _state.update { it.copy(isDeleteLotteryDialogShowing = isDialogShowing) }
        }

        private fun loadLottery(refresh: Boolean) {
            val current = state.value.lottery
            if (!refresh && (current.loadState == PageLoadState.Loading || current.endReached)) return

            if (refresh) lotteryJob?.cancel()
            val page = if (refresh) 0 else lotteryPage
            lotteryJob =
                launch {
                    _state.update {
                        it.copy(
                            lottery =
                                it.lottery.copy(
                                    loadState = PageLoadState.Loading,
                                    isRefreshing = refresh,
                                    endReached = if (refresh) false else it.lottery.endReached,
                                ),
                        )
                    }

                    loadLotteryRoundsUseCase(page = page, size = PAGE_SIZE)
                        .onSuccess { loaded ->
                            lotteryPage = page + 1
                            _state.update {
                                val items = if (refresh) loaded else it.lottery.items + loaded
                                it.copy(
                                    lottery =
                                        PagedContent(
                                            items = items,
                                            loadState = PageLoadState.Idle,
                                            endReached = loaded.size < PAGE_SIZE,
                                            isRefreshing = false,
                                        ),
                                )
                            }
                        }.onFailure {
                            _state.update {
                                it.copy(
                                    lottery =
                                        it.lottery.copy(
                                            loadState = PageLoadState.Error,
                                            isRefreshing = false,
                                        ),
                                )
                            }
                        }
                }
        }

        private fun loadPensionLottery(refresh: Boolean) {
            val current = state.value.pensionLottery
            if (!refresh && (current.loadState == PageLoadState.Loading || current.endReached)) return

            if (refresh) pensionLotteryJob?.cancel()
            val page = if (refresh) 0 else pensionLotteryPage
            pensionLotteryJob =
                launch {
                    _state.update {
                        it.copy(
                            pensionLottery =
                                it.pensionLottery.copy(
                                    loadState = PageLoadState.Loading,
                                    isRefreshing = refresh,
                                    endReached = if (refresh) false else it.pensionLottery.endReached,
                                ),
                        )
                    }

                    loadPensionLotteryRoundsUseCase(page = page, size = PAGE_SIZE)
                        .onSuccess { loaded ->
                            pensionLotteryPage = page + 1
                            _state.update {
                                val items = if (refresh) loaded else it.pensionLottery.items + loaded
                                it.copy(
                                    pensionLottery =
                                        PagedContent(
                                            items = items,
                                            loadState = PageLoadState.Idle,
                                            endReached = loaded.size < PAGE_SIZE,
                                            isRefreshing = false,
                                        ),
                                )
                            }
                        }.onFailure {
                            _state.update {
                                it.copy(
                                    pensionLottery =
                                        it.pensionLottery.copy(
                                            loadState = PageLoadState.Error,
                                            isRefreshing = false,
                                        ),
                                )
                            }
                        }
                }
        }

        private fun insertLotteries(lotteries: List<List<String>>) {
            launch {
                loading(isLoading = true)
                val results =
                    lotteries.map { lottery ->
                        insertLotteryUseCase(
                            firstNum = lottery[0].toInt(),
                            secondNum = lottery[1].toInt(),
                            thirdNum = lottery[2].toInt(),
                            fourthNum = lottery[3].toInt(),
                            fifthNum = lottery[4].toInt(),
                            sixthNum = lottery[5].toInt(),
                        )
                    }
                if (results.any { it.isSuccess }) {
                    loadLottery(refresh = true)
                }
                if (results.all { it.isSuccess }) {
                    _effect.send(Effect.ShowMessage(MyNumberMessage.LOTTERY_INSERT_SUCCESS))
                } else {
                    _effect.send(Effect.ShowMessage(MyNumberMessage.LOTTERY_INSERT_FAILED))
                }
                loading(false)
            }
        }

        private fun insertPensionLotteries(pensionLotteries: List<List<String>>) {
            launch {
                loading(isLoading = true)
                val results =
                    pensionLotteries.map { pensionLottery ->
                        insertPensionLotteryUseCase(
                            group = pensionLottery[0].toInt(),
                            firstNum = pensionLottery[1].toInt(),
                            secondNum = pensionLottery[2].toInt(),
                            thirdNum = pensionLottery[3].toInt(),
                            fourthNum = pensionLottery[4].toInt(),
                            fifthNum = pensionLottery[5].toInt(),
                            sixthNum = pensionLottery[6].toInt(),
                        )
                    }
                if (results.any { it.isSuccess }) {
                    loadPensionLottery(refresh = true)
                }
                if (results.all { it.isSuccess }) {
                    _effect.send(Effect.ShowMessage(MyNumberMessage.PENSION_LOTTERY_INSERT_SUCCESS))
                } else {
                    _effect.send(Effect.ShowMessage(MyNumberMessage.PENSION_LOTTERY_INSERT_FAILED))
                }
                loading(false)
            }
        }

        private fun onPickedImage() {
            launch {
                _effect.send(NavigateToGallery)
            }
        }

        private fun getLottoTextOfImage(imagePath: String) {
            readTicket(imagePath, parse = LotteryTicketText::lottoRows) { rows ->
                insertLotteries(lotteries = rows.toStringRows())
            }
        }

        private fun getPensionLottoTextOfImage(imagePath: String) {
            readTicket(imagePath, parse = LotteryTicketText::pensionRows) { rows ->
                insertPensionLotteries(pensionLotteries = rows.toStringRows())
            }
        }

        /**
         * 사진에서 번호 줄을 읽는다. 인식은 몇 초 걸려 로딩을 보이고, 하나도 못 찾으면 안내한다.
         * 예전에는 메인 스레드에서 돌아 화면이 멈췄고, 못 찾으면 아무 반응이 없었다.
         */
        private fun readTicket(
            imagePath: String,
            parse: (String) -> List<List<Int>>,
            onFound: (List<List<Int>>) -> Unit,
        ) {
            if (state.value.isLoading) return
            launch {
                loading(isLoading = true)
                val text =
                    try {
                        ocrService.getTextOfImage(imagePath)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        // 읽지 못한 것과 같게 안내한다. 사용자가 할 수 있는 일(다시 자르기)이 같다.
                        ""
                    }
                val rows = parse(text)
                loading(isLoading = false)
                if (rows.isEmpty()) {
                    _effect.send(Effect.ShowMessage(MyNumberMessage.TICKET_NUMBERS_NOT_FOUND))
                } else {
                    onFound(rows)
                }
            }
        }

        private fun List<List<Int>>.toStringRows(): List<List<String>> = map { row -> row.map(Int::toString) }

        private fun deleteLottery(userRoundIds: List<UserRoundId>) {
            launch {
                val results =
                    userRoundIds.map { (round, id) ->
                        deleteLotteryByRoundAndIdUseCase(round = round, id = id)
                    }
                loadLottery(refresh = true)
                notifyDeleted(results)
            }
        }

        private fun deletePensionLottery(userRoundIds: List<UserRoundId>) {
            launch {
                val results =
                    userRoundIds.map { (round, id) ->
                        deletePensionLotteryByRoundAndIdUseCase(round = round, id = id)
                    }
                loadPensionLottery(refresh = true)
                notifyDeleted(results)
            }
        }

        private fun deleteAllLottery() {
            launch {
                val result = deleteAllLotteryUseCase()
                loadLottery(refresh = true)
                notifyDeleted(listOf(result))
            }
        }

        private fun deleteAllPensionLottery() {
            launch {
                val result = deleteAllPensionLotteryUseCase()
                loadPensionLottery(refresh = true)
                notifyDeleted(listOf(result))
            }
        }

        /** 삭제는 되돌릴 수 없으니 결과를 반드시 알린다. 하나라도 실패하면 실패로 알린다. */
        private suspend fun notifyDeleted(results: List<Result<*>>) {
            val message =
                if (results.all { it.isSuccess }) {
                    MyNumberMessage.DELETE_SUCCESS
                } else {
                    MyNumberMessage.DELETE_FAILED
                }
            _effect.send(Effect.ShowMessage(message))
        }

        private fun loading(isLoading: Boolean) {
            _state.update { state ->
                state.copy(isLoading = isLoading)
            }
        }

        companion object {
            private const val PAGE_SIZE = 10
        }
    }
