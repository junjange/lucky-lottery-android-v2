package junjange.core.domain.rule

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * 추첨 일정. 회차 번호는 첫 추첨일부터 매주 한 번씩 올라가므로 날짜만으로 정해진다.
 *
 * - 로또 6/45: 2002-12-07(토) 1회, 매주 토요일 20:35 추첨
 * - 연금복권 720+: 2020-05-07(목) 1회, 매주 목요일 19:05 추첨
 *
 * 예전에는 "캐시에 처음 들어간 회차 + 1"로 다음 회차를 추측했다. 캐시에는 홈에서 넘겨 본 지난 회차나
 * 내 번호 목록이 조회한 회차가 먼저 들어갈 수 있어, 새로 담은 번호가 엉뚱한 회차로 저장될 수 있었다.
 *
 * 시각은 Kotlin 표준 kotlin.time을 쓴다(kotlinx-datetime 0.7부터 Clock·Instant가 그쪽으로 옮겨졌다).
 * Kotlin 안에서만 쓰므로 iOS 프레임워크의 Objective-C 헤더로는 내보내지 않는다.
 */
@OptIn(ExperimentalObjCRefinement::class, ExperimentalTime::class)
@HiddenFromObjC
object DrawSchedule {
    private val Kst = TimeZone.of("Asia/Seoul")
    private const val DAYS_PER_WEEK = 7

    private val LottoFirstDraw = LocalDate(2002, 12, 7)
    private val LottoDrawTime = LocalTime(20, 35)

    private val PensionFirstDraw = LocalDate(2020, 5, 7)
    private val PensionDrawTime = LocalTime(19, 5)

    // 시각 없는 버전을 따로 둔다. 기본값 매개변수로 두면 부르는 모듈도 Instant 타입을 알아야 한다.

    /** 지금 사면 들어가는 로또 회차. 추첨일 추첨 시각이 지나면 다음 회차다. */
    fun nextLottoRound(): Int = nextLottoRound(Clock.System.now())

    fun nextLottoRound(now: Instant): Int = nextRound(now, LottoFirstDraw, LottoDrawTime)

    /** 지금 사면 들어가는 연금복권 회차. */
    fun nextPensionRound(): Int = nextPensionRound(Clock.System.now())

    fun nextPensionRound(now: Instant): Int = nextRound(now, PensionFirstDraw, PensionDrawTime)

    /** 로또 [round]회의 추첨일. */
    fun lottoDrawDate(round: Int): LocalDate = drawDate(LottoFirstDraw, round)

    /** 연금복권 [round]회의 추첨일. */
    fun pensionDrawDate(round: Int): LocalDate = drawDate(PensionFirstDraw, round)

    private fun drawDate(
        first: LocalDate,
        round: Int,
    ): LocalDate = first.plus(DatePeriod(days = (round - 1) * DAYS_PER_WEEK))

    private fun nextRound(
        now: Instant,
        first: LocalDate,
        drawTime: LocalTime,
    ): Int {
        val local = now.toLocalDateTime(Kst)
        val days = first.daysUntil(local.date)
        // 오늘이 속한 주의 회차(추첨일이 오늘이거나 지났을 수 있다).
        var round = days.floorDiv(DAYS_PER_WEEK) + 1
        val roundDate = drawDate(first, round)
        val drawn = local.date > roundDate || (local.date == roundDate && local.time >= drawTime)
        if (drawn) round += 1
        return round
    }
}
