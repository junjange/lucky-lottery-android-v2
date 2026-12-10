package junjange.core.domain.rule

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TicketRulesTest {
    @Test
    fun lottoRandomGameIsValidAndSorted() {
        repeat(200) { seed ->
            val game = LottoRules.randomGame(Random(seed))
            assertTrue(LottoRules.isValidGame(game))
            assertEquals(game.sorted(), game)
        }
    }

    @Test
    fun lottoRejectsDuplicatesAndOutOfRange() {
        assertFalse(LottoRules.isValidGame(listOf(1, 1, 2, 3, 4, 5)))
        assertFalse(LottoRules.isValidGame(listOf(0, 1, 2, 3, 4, 5)))
        assertFalse(LottoRules.isValidGame(listOf(1, 2, 3, 4, 5, 46)))
        assertFalse(LottoRules.isValidGame(listOf(1, 2, 3, 4, 5)))
    }

    @Test
    fun pensionRandomIsValid() {
        repeat(200) { seed ->
            val random = Random(seed)
            assertTrue(PensionRules.isValidGame(PensionRules.randomGroup(random), PensionRules.randomDigits(random)))
        }
    }

    @Test
    fun pensionAllowsRepeatedDigitsButNotBadGroup() {
        assertTrue(PensionRules.isValidGame(3, listOf(1, 1, 2, 2, 3, 3)))
        assertFalse(PensionRules.isValidGame(6, listOf(1, 1, 2, 2, 3, 3)))
        assertFalse(PensionRules.isValidGame(0, listOf(1, 2, 3, 4, 5, 6)))
    }
}
