package junjange.core.local.datasource

import junjange.core.data.datasource.LotteryRoomDataSource
import junjange.core.data.model.local.LotteryNumberDto
import junjange.core.local.dao.LotteryDao
import junjange.core.local.model.toData
import junjange.core.local.model.toLocal
import junjange.core.data.util.suspendRunCatching

internal class LotteryRoomDataSourceImpl(
    private val dao: LotteryDao,
) : LotteryRoomDataSource {
    override suspend fun insertLottery(lotteryNumberDto: LotteryNumberDto): Result<Unit> =
        suspendRunCatching { dao.insertLottery(lottery = lotteryNumberDto.toLocal()) }

    override suspend fun getPagedRounds(
        limit: Int,
        offset: Int,
    ): Result<List<Int>> = suspendRunCatching { dao.getPagedRounds(limit = limit, offset = offset) }

    override suspend fun getLotteriesByRound(rounds: List<Int>): Result<List<LotteryNumberDto>> =
        suspendRunCatching { dao.getLotteriesByRounds(rounds = rounds).toData() }

    override suspend fun deleteLotteryByRoundAndId(
        round: Int,
        id: Long,
    ): Result<Unit> = suspendRunCatching { dao.deleteLotteryByRoundAndId(round = round, id = id) }

    override suspend fun deleteAllLottery(): Result<Unit> = suspendRunCatching { dao.deleteAllLottery() }
}
