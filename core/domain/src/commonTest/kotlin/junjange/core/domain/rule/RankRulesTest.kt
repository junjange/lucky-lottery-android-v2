package junjange.core.domain.rule

import junjange.core.domain.model.Rank
import kotlin.test.Test
import kotlin.test.assertEquals

class RankRulesTest {
    private val winning = listOf(3, 12, 18, 24, 33, 41)
    private val bonus = 7

    @Test
    fun lottoBonusCountsOnlyForSecondPrize() {
        assertEquals(Rank.FIRST, lottoRank(listOf(3, 12, 18, 24, 33, 41), winning, bonus))
        assertEquals(Rank.SECOND, lottoRank(listOf(3, 12, 18, 24, 33, 7), winning, bonus))
        assertEquals(Rank.THIRD, lottoRank(listOf(3, 12, 18, 24, 33, 45), winning, bonus))
        assertEquals(Rank.FOURTH, lottoRank(listOf(3, 12, 18, 24, 7, 45), winning, bonus))
        assertEquals(Rank.FIFTH, lottoRank(listOf(3, 12, 18, 1, 2, 45), winning, bonus))
    }

    @Test
    fun lottoTwoOrFewerMatchesLose() {
        assertEquals(Rank.NONE, lottoRank(listOf(3, 12, 7, 1, 2, 45), winning, bonus))
        assertEquals(Rank.NONE, lottoRank(listOf(3, 1, 2, 4, 5, 6), winning, bonus))
        assertEquals(Rank.NONE, lottoRank(listOf(1, 2, 4, 5, 6, 8), winning, bonus))
    }

    private val win720 = listOf(1, 2, 3, 4, 5, 6)
    private val bonus720 = listOf(9, 8, 7, 6, 5, 4)

    private fun rank720(
        group: Int,
        digits: String,
    ) = pensionRank(group, digits.map { it.digitToInt() }, 3, win720, bonus720)

    @Test
    fun pensionFirstNeedsGroupSecondDoesNot() {
        assertEquals(Rank.FIRST, rank720(3, "123456"))
        assertEquals(Rank.SECOND, rank720(5, "123456"))
    }

    @Test
    fun pensionThirdToSeventhCountTrailingDigits() {
        assertEquals(Rank.THIRD, rank720(1, "023456"))
        assertEquals(Rank.FOURTH, rank720(1, "003456"))
        assertEquals(Rank.FIFTH, rank720(1, "000456"))
        assertEquals(Rank.SIXTH, rank720(1, "000056"))
        assertEquals(Rank.SEVENTH, rank720(1, "000006"))
    }

    @Test
    fun pensionLeadingOnlyLosesAndBonusDigitsWinBonus() {
        assertEquals(Rank.NONE, rank720(3, "123450"))
        assertEquals(Rank.NONE, rank720(3, "100000"))
        assertEquals(Rank.BONUS, rank720(2, "987654"))
    }
}
