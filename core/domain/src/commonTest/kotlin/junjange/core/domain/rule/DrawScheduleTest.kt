package junjange.core.domain.rule

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class DrawScheduleTest {
    private fun kst(text: String): Instant = Instant.parse("$text+09:00")

    @Test
    fun lottoDrawDatesMatchKnownRounds() {
        assertEquals(LocalDate(2002, 12, 7), DrawSchedule.lottoDrawDate(1))
        assertEquals(LocalDate(2026, 12, 5), DrawSchedule.lottoDrawDate(1253))
    }

    @Test
    fun pensionDrawDatesMatchKnownRounds() {
        assertEquals(LocalDate(2020, 5, 7), DrawSchedule.pensionDrawDate(1))
        assertEquals(LocalDate(2026, 12, 3), DrawSchedule.pensionDrawDate(344))
    }

    @Test
    fun lottoRoundBeforeAndAfterSaturdayDraw() {
        // 1253회 추첨일(토) 추첨 전에는 1253회, 추첨 뒤에는 1254회를 산다.
        assertEquals(1253, DrawSchedule.nextLottoRound(kst("2026-12-05T20:00:00")))
        assertEquals(1254, DrawSchedule.nextLottoRound(kst("2026-12-05T20:35:00")))
        assertEquals(1254, DrawSchedule.nextLottoRound(kst("2026-12-06T09:00:00")))
        assertEquals(1254, DrawSchedule.nextLottoRound(kst("2026-12-10T12:00:00")))
        assertEquals(1254, DrawSchedule.nextLottoRound(kst("2026-12-12T20:34:59")))
    }

    @Test
    fun pensionRoundBeforeAndAfterThursdayDraw() {
        assertEquals(344, DrawSchedule.nextPensionRound(kst("2026-12-03T19:00:00")))
        assertEquals(345, DrawSchedule.nextPensionRound(kst("2026-12-03T19:05:00")))
        assertEquals(345, DrawSchedule.nextPensionRound(kst("2026-12-10T12:00:00")))
    }

    @Test
    fun kstDateIsUsedNotUtc() {
        // 한국 시간 일요일 새벽 1시 = UTC 토요일 16시. 한국 날짜로 보면 이미 추첨이 지났다.
        assertEquals(1254, DrawSchedule.nextLottoRound(Instant.parse("2026-12-05T16:00:00Z")))
    }
}
