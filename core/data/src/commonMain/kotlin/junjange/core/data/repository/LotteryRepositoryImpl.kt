package junjange.core.data.repository

import junjange.core.data.datasource.LotteryDataSource
import junjange.core.data.datasource.LotteryRoomDataSource
import junjange.core.data.mapper.lottoRank
import junjange.core.data.mapper.toCorrectNumbers
import junjange.core.data.mapper.toDomain
import junjange.core.data.mapper.toWinningLotteryNumbers
import junjange.core.data.model.local.LotteryNumberDto
import junjange.core.data.util.suspendRunCatching
import junjange.core.domain.model.LotteryGetContent
import junjange.core.domain.model.LotteryGetNumbers
import junjange.core.domain.model.LotteryNumbers
import junjange.core.domain.repository.LotteryRepository
import junjange.core.domain.rule.DrawSchedule
import kotlinx.datetime.Clock

internal class LotteryRepositoryImpl
    constructor(
        private val lotteryDataSource: LotteryDataSource,
        private val lotteryRoomDataSource: LotteryRoomDataSource,
    ) : LotteryRepository {
        private val lottery: LinkedHashMap<Int, LotteryNumbers> = linkedMapOf()

        override suspend fun loadLotteryRounds(
            page: Int,
            size: Int,
        ): Result<List<LotteryGetContent>> =
            // Room 실패를 Result로 돌려준다. 예전에는 getOrThrow가 예외를 밖으로 던져, ViewModel이 실패를 받지 못하고
            // 로딩이 끝나지 않았다.
            suspendRunCatching {
                val pagedRounds =
                    lotteryRoomDataSource
                        .getPagedRounds(limit = size, offset = page * size)
                        .getOrThrow()

                if (pagedRounds.isEmpty()) return@suspendRunCatching emptyList()

                val lotteries =
                    lotteryRoomDataSource.getLotteriesByRound(pagedRounds).getOrThrow()

                getWinningLotteries(pagedRounds, lotteries).getOrThrow()
            }

        override suspend fun insertLottery(
            firstNum: Int,
            secondNum: Int,
            thirdNum: Int,
            fourthNum: Int,
            fifthNum: Int,
            sixthNum: Int,
        ): Result<Unit> {
            // 지금 사면 들어가는 회차. 날짜로 정해지므로 네트워크나 캐시에 기대지 않는다.
            val round = DrawSchedule.nextLottoRound(Clock.System.now())

            val lotteryNumberDto =
                LotteryNumberDto(
                    round = round,
                    firstNum = firstNum,
                    secondNum = secondNum,
                    thirdNum = thirdNum,
                    fourthNum = fourthNum,
                    fifthNum = fifthNum,
                    sixthNum = sixthNum,
                )
            return lotteryRoomDataSource.insertLottery(lotteryNumberDto = lotteryNumberDto)
        }

        override suspend fun deleteLotteryByRoundAndId(
            round: Int,
            id: Long,
        ): Result<Unit> = lotteryRoomDataSource.deleteLotteryByRoundAndId(round = round, id = id)

        override suspend fun deleteAllLottery(): Result<Unit> = lotteryRoomDataSource.deleteAllLottery()

        private suspend fun getWinningLotteries(
            pagedRounds: List<Int>,
            lotteries: List<LotteryNumberDto>,
        ): Result<List<LotteryGetContent>> =
            suspendRunCatching {
                pagedRounds.map { round ->
                    val lotteryNumbers = getLottoNumber(drwNo = round).getOrNull()
                    val winningLotteryNumbers = lotteryNumbers?.toWinningLotteryNumbers()
                    val winningDate = lotteryNumbers?.winningDate ?: DrawSchedule.lottoDrawDate(round).toString()
                    LotteryGetContent(
                        round = round,
                        winningDate = winningDate,
                        winningLotteryNumbers = winningLotteryNumbers,
                        lotteryGetNumbers =
                            lotteries.filter { it.round == round }.map { lottery ->
                                val (correctNumbers, checkWinningBonus) =
                                    winningLotteryNumbers?.toCorrectNumbers(lottery) ?: Pair(
                                        null,
                                        false,
                                    )

                                // 추첨 전 회차는 당첨번호가 없다.
                                val rank =
                                    winningLotteryNumbers?.let { winning ->
                                        lottoRank(
                                            numbers =
                                                listOf(
                                                    lottery.firstNum,
                                                    lottery.secondNum,
                                                    lottery.thirdNum,
                                                    lottery.fourthNum,
                                                    lottery.fifthNum,
                                                    lottery.sixthNum,
                                                ),
                                            winning =
                                                listOf(
                                                    winning.firstNum,
                                                    winning.secondNum,
                                                    winning.thirdNum,
                                                    winning.fourthNum,
                                                    winning.fifthNum,
                                                    winning.sixthNum,
                                                ),
                                            bonus = winning.bonusNum,
                                        )
                                    } ?: "미발표"

                                LotteryGetNumbers(
                                    id = lottery.id,
                                    firstNum = lottery.firstNum,
                                    secondNum = lottery.secondNum,
                                    thirdNum = lottery.thirdNum,
                                    fourthNum = lottery.fourthNum,
                                    fifthNum = lottery.fifthNum,
                                    sixthNum = lottery.sixthNum,
                                    correctNumbers = correctNumbers,
                                    rank = rank,
                                )
                            },
                    )
                }
            }

        override suspend fun getLotteryRound(): Result<Int> = lotteryDataSource.getLotteryRound()

        override suspend fun getLottoNumber(drwNo: Int): Result<LotteryNumbers> {
            lottery[drwNo]?.let {
                return Result.success(it)
            }

            val lotteryNumbers =
                lotteryDataSource.getLottoNumber(drwNo = drwNo).mapCatching { it.toDomain() }

            if (lotteryNumbers.isSuccess) {
                lottery[drwNo] = lotteryNumbers.getOrThrow()
            }

            return lotteryNumbers
        }
    }
