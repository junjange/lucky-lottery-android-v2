package junjange.core.data.repository

import junjange.core.data.datasource.LotteryDataSource
import junjange.core.data.datasource.PensionLotteryRoomDataSource
import junjange.core.data.mapper.pensionRank
import junjange.core.data.mapper.toBonusCorrectNumbers
import junjange.core.data.mapper.toCorrectNumbers
import junjange.core.data.mapper.toDomain
import junjange.core.data.mapper.toWinningPensionLotteryBonusNumbers
import junjange.core.data.mapper.toWinningPensionLotteryNumbers
import junjange.core.data.model.local.PensionLotteryNumberDto
import junjange.core.data.util.suspendRunCatching
import junjange.core.domain.model.PensionLotteryGetContent
import junjange.core.domain.model.PensionLotteryHome
import junjange.core.domain.model.PensionLotteryNumbers
import junjange.core.domain.repository.PensionLotteryRepository
import junjange.core.domain.rule.DrawSchedule
import kotlinx.datetime.Clock

internal class PensionLotteryRepositoryImpl
    constructor(
        private val lotteryDataSource: LotteryDataSource,
        private val pensionLotteryRoomDataSource: PensionLotteryRoomDataSource,
    ) : PensionLotteryRepository {
        private val pensionLottery: LinkedHashMap<Int, PensionLotteryHome> = linkedMapOf()

        override suspend fun getPensionLotteryRound(): Result<Int> = lotteryDataSource.getPensionLotteryRound()

        override suspend fun getPensionLottoNumber(drwNo: Int): Result<PensionLotteryHome> {
            pensionLottery[drwNo]?.let {
                return Result.success(it)
            }

            val pensionLotteryHome =
                lotteryDataSource
                    .getPensionLottoNumber(drwNo = drwNo)
                    .mapCatching { it.toDomain() }

            if (pensionLotteryHome.isSuccess) {
                pensionLottery[drwNo] = pensionLotteryHome.getOrThrow()
            }

            return pensionLotteryHome
        }

        override suspend fun loadPensionLotteryRounds(
            page: Int,
            size: Int,
        ): Result<List<PensionLotteryGetContent>> =
            // Room 실패를 Result로 돌려준다. 예전에는 getOrThrow가 예외를 밖으로 던져, ViewModel이 실패를 받지 못하고
            // 로딩이 끝나지 않았다.
            suspendRunCatching {
                val pagedRounds =
                    pensionLotteryRoomDataSource
                        .getPagedRounds(limit = size, offset = page * size)
                        .getOrThrow()

                if (pagedRounds.isEmpty()) return@suspendRunCatching emptyList()

                val lotteries =
                    pensionLotteryRoomDataSource
                        .getPensionLotteriesByRound(pagedRounds)
                        .getOrThrow()

                getWinningPensionLotteries(pagedRounds, lotteries).getOrThrow()
            }

        override suspend fun insertPensionLottery(
            group: Int,
            firstNum: Int,
            secondNum: Int,
            thirdNum: Int,
            fourthNum: Int,
            fifthNum: Int,
            sixthNum: Int,
        ): Result<Unit> {
            // 지금 사면 들어가는 회차. 날짜로 정해지므로 네트워크나 캐시에 기대지 않는다.
            val round = DrawSchedule.nextPensionRound(Clock.System.now())

            val pensionLotteryNumberDto =
                PensionLotteryNumberDto(
                    round = round,
                    group = group,
                    firstNum = firstNum,
                    secondNum = secondNum,
                    thirdNum = thirdNum,
                    fourthNum = fourthNum,
                    fifthNum = fifthNum,
                    sixthNum = sixthNum,
                )
            return pensionLotteryRoomDataSource.insertPensionLottery(pensionLotteryNumberDto = pensionLotteryNumberDto)
        }

        override suspend fun deletePensionLotteryByRoundAndId(
            round: Int,
            id: Long,
        ): Result<Unit> =
            pensionLotteryRoomDataSource.deletePensionLotteryByRoundAndId(
                round = round,
                id = id,
            )

        override suspend fun deleteAllPensionLottery(): Result<Unit> = pensionLotteryRoomDataSource.deleteAllPensionLottery()

        private suspend fun getWinningPensionLotteries(
            pagedRounds: List<Int>,
            pensionLotteries: List<PensionLotteryNumberDto>,
        ): Result<List<PensionLotteryGetContent>> =
            suspendRunCatching {
                pagedRounds.map { round ->
                    val pensionLotteryNumbers = getPensionLottoNumber(drwNo = round).getOrNull()
                    val winningLotteryNumbers =
                        pensionLotteryNumbers?.toWinningPensionLotteryNumbers()
                    val winningPensionLotteryBonusNumbers =
                        pensionLotteryNumbers?.toWinningPensionLotteryBonusNumbers()
                    val winningDate = pensionLotteryNumbers?.winningDate ?: DrawSchedule.pensionDrawDate(round).toString()

                    PensionLotteryGetContent(
                        round = round,
                        winningDate = winningDate,
                        checkWinningBonus = false,
                        winningPensionLotteryBonusNumbers = null,
                        winningPensionLotteryNumbers = winningLotteryNumbers,
                        pensionLotteryNumbers =
                            pensionLotteries.filter { it.round == round }.map { pensionLottery ->
                                val correctNumbers =
                                    winningLotteryNumbers?.toCorrectNumbers(pensionLottery)
                                val bonusCorrectNumbers =
                                    winningPensionLotteryBonusNumbers?.toBonusCorrectNumbers(
                                        pensionLottery,
                                    )
                                val checkWinningBonus = bonusCorrectNumbers?.all { it } ?: false

                                // 추첨 전 회차는 당첨번호가 없다.
                                val rank =
                                    winningLotteryNumbers?.let { winning ->
                                        pensionRank(
                                            group = pensionLottery.group,
                                            digits =
                                                listOf(
                                                    pensionLottery.firstNum,
                                                    pensionLottery.secondNum,
                                                    pensionLottery.thirdNum,
                                                    pensionLottery.fourthNum,
                                                    pensionLottery.fifthNum,
                                                    pensionLottery.sixthNum,
                                                ),
                                            winningGroup = winning.group,
                                            winningDigits =
                                                listOf(
                                                    winning.firstNum,
                                                    winning.secondNum,
                                                    winning.thirdNum,
                                                    winning.fourthNum,
                                                    winning.fifthNum,
                                                    winning.sixthNum,
                                                ),
                                            bonusDigits =
                                                winningPensionLotteryBonusNumbers?.let { bonus ->
                                                    listOf(
                                                        bonus.firstNum,
                                                        bonus.secondNum,
                                                        bonus.thirdNum,
                                                        bonus.fourthNum,
                                                        bonus.fifthNum,
                                                        bonus.sixthNum,
                                                    )
                                                },
                                        )
                                    } ?: "미발표"

                                PensionLotteryNumbers(
                                    id = pensionLottery.id,
                                    group = pensionLottery.group,
                                    firstNum = pensionLottery.firstNum,
                                    secondNum = pensionLottery.secondNum,
                                    thirdNum = pensionLottery.thirdNum,
                                    fourthNum = pensionLottery.fourthNum,
                                    fifthNum = pensionLottery.fifthNum,
                                    sixthNum = pensionLottery.sixthNum,
                                    rank = rank,
                                    checkWinningBonus = checkWinningBonus,
                                    correctNumbers = correctNumbers,
                                    bonusCorrectNumbers = bonusCorrectNumbers,
                                )
                            },
                    )
                }
            }
    }
