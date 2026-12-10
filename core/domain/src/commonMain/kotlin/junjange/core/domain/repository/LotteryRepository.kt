package junjange.core.domain.repository

import junjange.core.domain.model.LotteryGetContent
import junjange.core.domain.model.LotteryNumbers

interface LotteryRepository {
    suspend fun getLotteryRound(): Result<Int>

    suspend fun getLottoNumber(drwNo: Int): Result<LotteryNumbers>

    suspend fun loadLotteryRounds(
        page: Int,
        size: Int,
    ): Result<List<LotteryGetContent>>

    suspend fun insertLottery(
        firstNum: Int,
        secondNum: Int,
        thirdNum: Int,
        fourthNum: Int,
        fifthNum: Int,
        sixthNum: Int,
    ): Result<Unit>

    suspend fun deleteLotteryByRoundAndId(
        round: Int,
        id: Long,
    ): Result<Unit>

    suspend fun deleteAllLottery(): Result<Unit>
}
