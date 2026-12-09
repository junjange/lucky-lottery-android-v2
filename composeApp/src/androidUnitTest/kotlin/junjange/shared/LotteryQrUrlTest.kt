package junjange.shared

import junjange.feature.home.lotteryQrUrlOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LotteryQrUrlTest {
    @Test
    fun `동행복권 당첨 확인 주소는 그대로 통과한다`() {
        val lotto = "http://m.dhlottery.co.kr/?v=1150q031317243440q0207121931m"
        assertEquals(lotto, lotteryQrUrlOrNull(lotto))
        assertEquals("https://dhlottery.co.kr/qr.do", lotteryQrUrlOrNull("  https://dhlottery.co.kr/qr.do \n"))
    }

    @Test
    fun `취소나 빈 값은 null`() {
        assertNull(lotteryQrUrlOrNull(null))
        assertNull(lotteryQrUrlOrNull(""))
    }

    @Test
    fun `다른 도메인과 주소가 아닌 글자는 막는다`() {
        assertNull(lotteryQrUrlOrNull("https://example.com"))
        assertNull(lotteryQrUrlOrNull("https://evildhlottery.co.kr"))
        assertNull(lotteryQrUrlOrNull("https://dhlottery.co.kr.evil.com/"))
        assertNull(lotteryQrUrlOrNull("https://dhlottery.co.kr@evil.com"))
        assertNull(lotteryQrUrlOrNull("javascript:alert(1)"))
        assertNull(lotteryQrUrlOrNull("그냥 글자"))
    }
}
