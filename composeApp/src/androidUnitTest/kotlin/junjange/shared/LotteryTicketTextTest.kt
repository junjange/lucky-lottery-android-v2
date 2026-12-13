package junjange.shared

import junjange.core.domain.model.LottoPick
import junjange.core.domain.model.PensionPick
import junjange.feature.mynumber.LotteryTicketText
import org.junit.Assert.assertEquals
import org.junit.Test

class LotteryTicketTextTest {
    @Test
    fun `로또 - 줄 이름과 빈 줄, 회차 줄이 섞여도 번호 줄만 고른다`() {
        val text =
            """
            제 1150 회
            발행일 2026/12/05
            A 자 동 03 12 18 24 33 41
            B 수 동 1 2 3 4 5 45

            """.trimIndent() + "\n"
        assertEquals(
            listOf(LottoPick(listOf(3, 12, 18, 24, 33, 41)), LottoPick(listOf(1, 2, 3, 4, 5, 45))),
            LotteryTicketText.lottoRows(text),
        )
    }

    @Test
    fun `로또 - 범위 밖, 중복, 개수 다른 줄은 버린다`() {
        val text = "1 2 3 4 5 46\n1 1 2 3 4 5\n1 2 3 4 5\n1 2 3 4 5 6 7\n100 2 3 4 5 6"
        assertEquals(emptyList<LottoPick>(), LotteryTicketText.lottoRows(text))
    }

    @Test
    fun `연금 - 조 표기와 띄어쓰기가 달라도 읽는다`() {
        val text = "3조 1 2 3 4 5 6\n5 조 098765\n1234567\n추첨일 2026 12 03"
        assertEquals(
            listOf(
                PensionPick(3, listOf(1, 2, 3, 4, 5, 6)),
                PensionPick(5, listOf(0, 9, 8, 7, 6, 5)),
                PensionPick(1, listOf(2, 3, 4, 5, 6, 7)),
            ),
            LotteryTicketText.pensionRows(text),
        )
    }

    @Test
    fun `연금 - 조가 1~5가 아니거나 날짜처럼 다른 글자가 섞인 줄은 버린다`() {
        val text = "6조 123456\n0조 123456\n2026.12.03\n발행 1234567"
        assertEquals(emptyList<PensionPick>(), LotteryTicketText.pensionRows(text))
    }
}
