package junjange.core.data.repository

import junjange.core.data.datasource.LotteryDataSource
import junjange.core.data.datasource.LotteryRoomDataSource
import junjange.core.data.datasource.PensionLotteryRoomDataSource
import junjange.core.data.model.local.LotteryNumberDto
import junjange.core.data.model.local.PensionLotteryNumberDto
import junjange.core.data.util.suspendRunCatching
import junjange.core.domain.repository.DevDataRepository
import kotlin.random.Random

/**
 * 스토어 스크린샷에 쓰는 예시 번호. 실제 당첨번호를 받아 와서, 화면에 여러 등수가 고르게 보이도록
 * 맞춘 개수를 정해 번호를 만든다(등수는 앱이 평소처럼 당첨번호와 비교해 계산한다).
 *
 * - 로또: 추첨 전 회차 3게임, 지난 회차에 1등/4등/낙첨, 두 회차 전에 5등/낙첨, 세 회차 전에 낙첨 2게임
 *   (목록은 나중에 넣은 줄이 위에 온다. 지난 회차는 1등이 맨 위에 보이도록 낙첨, 4등, 1등 순서로 넣는다.)
 * - 연금복권: 추첨 전 회차 2장, 지난 회차에 5등/7등, 두 회차 전에 6등/낙첨
 */
internal class DevDataRepositoryImpl(
    private val lotteryDataSource: LotteryDataSource,
    private val lotteryRoomDataSource: LotteryRoomDataSource,
    private val pensionLotteryRoomDataSource: PensionLotteryRoomDataSource,
) : DevDataRepository {
    override suspend fun replaceWithDummyData(): Result<Unit> =
        suspendRunCatching {
            lotteryRoomDataSource.deleteAllLottery().getOrThrow()
            pensionLotteryRoomDataSource.deleteAllPensionLottery().getOrThrow()
            insertLotto()
            insertPension()
        }

    private suspend fun insertLotto() {
        val latest = lotteryDataSource.getLotteryRound().getOrThrow()
        // 추첨 전 회차: 아무 번호나.
        listOf(
            listOf(3, 11, 19, 27, 34, 42),
            listOf(7, 14, 21, 28, 35, 41),
            listOf(1, 9, 17, 25, 33, 45),
        ).forEach { lotto(latest + 1, it) }

        mapOf(
            latest to listOf(1, 4, 6),
            latest - 1 to listOf(3, 2),
            latest - 2 to listOf(1, 0),
        ).forEach { (round, matchCounts) ->
            val winning = lotteryDataSource.getLottoNumber(round).getOrThrow()
            val main = listOf(winning.drwtNo1, winning.drwtNo2, winning.drwtNo3, winning.drwtNo4, winning.drwtNo5, winning.drwtNo6)
            val losing = (1..45).filter { it !in main && it != winning.bnusNo }
            matchCounts.forEachIndexed { index, matches ->
                // 맞힐 번호는 당첨번호 앞에서부터, 나머지는 당첨되지 않은 번호를 줄마다 고정된 시드로 섞어 고른다.
                // (앞에서부터 차례로 고르면 "1 2 3 4 5"처럼 인위적인 줄이 나왔다.)
                val picked = main.take(matches) + losing.shuffled(Random(round * 10 + index)).take(6 - matches)
                lotto(round, picked.sorted())
            }
        }
    }

    private suspend fun insertPension() {
        val latest = lotteryDataSource.getPensionLotteryRound().getOrThrow()
        pension(latest + 1, 2, listOf(4, 8, 1, 5, 9, 2))
        pension(latest + 1, 5, listOf(0, 3, 7, 6, 4, 1))

        mapOf(
            latest to listOf(3, 1),
            latest - 1 to listOf(2, 0),
        ).forEach { (round, trailingMatches) ->
            val winning = lotteryDataSource.getPensionLottoNumber(round).getOrThrow()
            val digits =
                listOf(
                    winning.winningFirstNum,
                    winning.winningSecondNum,
                    winning.winningThirdNum,
                    winning.winningFourthNum,
                    winning.winningFifthNum,
                    winning.winningSixthNum,
                )
            trailingMatches.forEach { matches ->
                // 끝에서 matches자리만 맞히고, 바로 앞자리는 일부러 틀리게 한다(연속이 끊겨야 그 등수다).
                val mine =
                    digits.mapIndexed { i, d ->
                        if (i >= 6 - matches) d else (d + 1 + i) % 10
                    }
                val group = winning.lotteryGroup % 5 + 1
                pension(round, group, mine)
            }
        }
    }

    private suspend fun lotto(
        round: Int,
        numbers: List<Int>,
    ) {
        lotteryRoomDataSource
            .insertLottery(
                LotteryNumberDto(
                    round = round,
                    firstNum = numbers[0],
                    secondNum = numbers[1],
                    thirdNum = numbers[2],
                    fourthNum = numbers[3],
                    fifthNum = numbers[4],
                    sixthNum = numbers[5],
                ),
            ).getOrThrow()
    }

    private suspend fun pension(
        round: Int,
        group: Int,
        digits: List<Int>,
    ) {
        pensionLotteryRoomDataSource
            .insertPensionLottery(
                PensionLotteryNumberDto(
                    round = round,
                    group = group,
                    firstNum = digits[0],
                    secondNum = digits[1],
                    thirdNum = digits[2],
                    fourthNum = digits[3],
                    fifthNum = digits[4],
                    sixthNum = digits[5],
                ),
            ).getOrThrow()
    }
}
