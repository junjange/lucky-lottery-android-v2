package junjange.core.local.datasource

import junjange.core.data.datasource.PensionLotteryRoomDataSource
import junjange.core.data.model.local.PensionLotteryNumberDto
import junjange.core.local.dao.PensionLotteryDao
import junjange.core.local.model.toData
import junjange.core.local.model.toLocal
import junjange.core.data.util.suspendRunCatching

internal class PensionLotteryRoomDataSourceImpl(
    private val dao: PensionLotteryDao,
) : PensionLotteryRoomDataSource {
    override suspend fun insertPensionLottery(pensionLotteryNumberDto: PensionLotteryNumberDto): Result<Unit> =
        suspendRunCatching { dao.insertPensionLottery(pensionLottery = pensionLotteryNumberDto.toLocal()) }

    override suspend fun getPagedRounds(
        limit: Int,
        offset: Int,
    ): Result<List<Int>> = suspendRunCatching { dao.getPagedRounds(limit = limit, offset = offset) }

    override suspend fun getPensionLotteriesByRound(rounds: List<Int>): Result<List<PensionLotteryNumberDto>> =
        suspendRunCatching { dao.getPensionLotteriesByRounds(rounds = rounds).toData() }

    override suspend fun deletePensionLotteryByRoundAndId(
        round: Int,
        id: Long,
    ): Result<Unit> = suspendRunCatching { dao.deletePensionLotteryByRoundAndId(round = round, id = id) }

    override suspend fun deleteAllPensionLottery(): Result<Unit> = suspendRunCatching { dao.deleteAllPensionLottery() }
}
