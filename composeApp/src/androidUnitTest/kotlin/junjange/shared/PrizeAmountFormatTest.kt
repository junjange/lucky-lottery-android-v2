package junjange.shared

import junjange.core.ui.component.formatPrizeAmount
import org.junit.Assert.assertEquals
import org.junit.Test

class PrizeAmountFormatTest {
    @Test
    fun `억과 만을 함께 읽고 천 단위 쉼표를 넣는다`() {
        assertEquals("23억 4,567만원", 2_345_678_900L.formatPrizeAmount())
        assertEquals("1,234억 5만원", 123_400_050_000L.formatPrizeAmount())
    }

    @Test
    fun `딱 떨어지는 단위와 작은 금액`() {
        assertEquals("23억원", 2_300_000_000L.formatPrizeAmount())
        assertEquals("1,234만원", 12_340_000L.formatPrizeAmount())
        assertEquals("5,000원", 5_000L.formatPrizeAmount())
        assertEquals("0원", 0L.formatPrizeAmount())
    }
}
