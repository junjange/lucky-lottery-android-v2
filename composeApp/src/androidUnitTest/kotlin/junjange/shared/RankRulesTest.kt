package junjange.shared

import junjange.core.data.mapper.lottoRank
import junjange.core.data.mapper.pensionRank
import org.junit.Assert.assertEquals
import org.junit.Test

class RankRulesTest {
    private val winning = listOf(3, 12, 18, 24, 33, 41)
    private val bonus = 7

    @Test
    fun `로또 - 보너스는 2등 판정에만 쓴다`() {
        assertEquals("FIRST", lottoRank(listOf(3, 12, 18, 24, 33, 41), winning, bonus))
        assertEquals("SECOND", lottoRank(listOf(3, 12, 18, 24, 33, 7), winning, bonus))
        assertEquals("THIRD", lottoRank(listOf(3, 12, 18, 24, 33, 45), winning, bonus))
        assertEquals("FOURTH", lottoRank(listOf(3, 12, 18, 24, 7, 45), winning, bonus))
        assertEquals("FIFTH", lottoRank(listOf(3, 12, 18, 1, 2, 45), winning, bonus))
    }

    @Test
    fun `로또 - 두 개 이하는 낙첨이다 (6등 7등은 없다)`() {
        assertEquals("NONE", lottoRank(listOf(3, 12, 7, 1, 2, 45), winning, bonus))
        assertEquals("NONE", lottoRank(listOf(3, 1, 2, 4, 5, 6), winning, bonus))
        assertEquals("NONE", lottoRank(listOf(1, 2, 4, 5, 6, 8), winning, bonus))
    }

    private val win720 = listOf(1, 2, 3, 4, 5, 6)
    private val bonus720 = listOf(9, 8, 7, 6, 5, 4)

    private fun rank720(
        group: Int,
        digits: String,
    ) = pensionRank(group, digits.map { it.digitToInt() }, 3, win720, bonus720)

    @Test
    fun `연금 - 1등은 조까지, 2등은 여섯 자리만`() {
        assertEquals("FIRST", rank720(3, "123456"))
        assertEquals("SECOND", rank720(5, "123456"))
    }

    @Test
    fun `연금 - 3등부터는 끝자리부터 연속으로 맞춘 수`() {
        assertEquals("THIRD", rank720(1, "023456"))
        assertEquals("FOURTH", rank720(1, "003456"))
        assertEquals("FIFTH", rank720(1, "000456"))
        assertEquals("SIXTH", rank720(1, "000056"))
        assertEquals("SEVENTH", rank720(1, "000006"))
    }

    @Test
    fun `연금 - 앞자리만 맞거나 끝자리가 틀리면 낙첨, 보너스 번호 여섯 자리면 보너스`() {
        assertEquals("NONE", rank720(3, "123450"))
        assertEquals("NONE", rank720(3, "100000"))
        assertEquals("BONUS", rank720(2, "987654"))
    }
}
