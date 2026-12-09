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
import junjange.core.domain.model.LotteryRandomNumbers
import junjange.core.domain.repository.LotteryRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

internal class LotteryRepositoryImpl
    constructor(
        private val lotteryDataSource: LotteryDataSource,
        private val lotteryRoomDataSource: LotteryRoomDataSource,
    ) : LotteryRepository {
        private val lottery: LinkedHashMap<Int, LotteryNumbers> = linkedMapOf()

        private val nextLotteryRound
            get() = lottery.keys.firstOrNull()?.plus(1)

        private val nextLotteryWinningDate
            get() = addDaysToDate(lottery.values.firstOrNull()?.winningDate)

        override suspend fun loadLotteryRounds(
            page: Int,
            size: Int,
        ): Result<List<LotteryGetContent>> {
            val pagedRounds =
                lotteryRoomDataSource
                    .getPagedRounds(limit = size, offset = page * size)
                    .getOrThrow()

            if (pagedRounds.isEmpty()) return Result.success(emptyList())

            val lotteries =
                lotteryRoomDataSource.getLotteriesByRound(pagedRounds).getOrThrow()

            return getWinningLotteries(pagedRounds, lotteries)
        }

        override suspend fun insertLottery(
            firstNum: Int,
            secondNum: Int,
            thirdNum: Int,
            fourthNum: Int,
            fifthNum: Int,
            sixthNum: Int,
        ): Result<Unit> {
            val round =
                nextLotteryRound ?: run {
                    getLotteryRound()
                        .map { it + 1 }
                        .getOrElse { return Result.failure(it) }
                }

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
                    val winningDate = lotteryNumbers?.winningDate ?: nextLotteryWinningDate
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

        override suspend fun getLotteryRandom(): Result<LotteryRandomNumbers> =
            suspendRunCatching {
                val round =
                    nextLotteryRound ?: run {
                        getLotteryRound()
                            .map { it + 1 }
                            .getOrElse { throw it }
                    }

                val randomNumbers = generateNumbers()
                LotteryRandomNumbers(
                    round = round,
                    winningDate = nextLotteryWinningDate,
                    firstNum = randomNumbers[0],
                    secondNum = randomNumbers[1],
                    thirdNum = randomNumbers[2],
                    fourthNum = randomNumbers[3],
                    fifthNum = randomNumbers[4],
                    sixthNum = randomNumbers[5],
                )
            }

        // 로또 번호는 늘 작은 수부터 읽는다(용지, 당첨번호, 내 번호 목록 모두 오름차순).
        private fun generateNumbers(): List<Int> = (1..45).shuffled().take(6).sorted()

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

        private fun addDaysToDate(dateStr: String?): String {
            if (dateStr != null) {
                val date = LocalDate.parse(dateStr)
                return date.plus(7, DateTimeUnit.DAY).toString()
            } else {
                val today = Clock.System.todayIn(TimeZone.of("Asia/Seoul"))
                val dayOfWeek = today.dayOfWeek
                val daysUntilSaturday = (DayOfWeek.SATURDAY.ordinal - dayOfWeek.ordinal + 7) % 7
                return today.plus(daysUntilSaturday, DateTimeUnit.DAY).toString()
            }
        }
    }
