package junjange.core.domain.rule

import junjange.core.domain.model.Rank

/*
 * 등수 계산. 동행복권이 안내하는 당첨 기준을 그대로 옮긴다. 업무 규칙이라 domain에 둔다.
 *
 * 예전 계산은 두 복권 모두 틀렸다.
 * - 로또 6/45: 보너스 번호를 여섯 개 맞춘 수에 함께 셌다. 그래서 다섯 개 + 보너스가 1등으로 나왔고,
 *   있지도 않은 6등(2개), 7등(1개)이 나왔다.
 * - 연금복권 720+: 자리를 끝에서부터 연속으로 맞춘 수가 아니라 아무 자리나 맞은 수를 셌고, 조도 한 자리로 셌다.
 *   그래서 첫 자리만 맞아도 7등이었고, 보너스 당첨은 아예 나오지 않았다.
 */

/**
 * 로또 6/45. 1등 6개, 2등 5개 + 보너스, 3등 5개, 4등 4개, 5등 3개, 나머지는 낙첨.
 *
 * @param numbers 산 번호 여섯 개.
 * @param winning 당첨번호 여섯 개(보너스 제외).
 */
fun lottoRank(
    numbers: List<Int>,
    winning: List<Int>,
    bonus: Int,
): Rank =
    when (numbers.count { it in winning }) {
        6 -> Rank.FIRST
        5 -> if (bonus in numbers) Rank.SECOND else Rank.THIRD
        4 -> Rank.FOURTH
        3 -> Rank.FIFTH
        else -> Rank.NONE
    }

/**
 * 연금복권 720+. 1등 조 + 여섯 자리, 2등 여섯 자리(조 상관없음), 3~7등은 끝자리부터 연속으로 맞춘 수
 * (5자리 3등 … 1자리 7등). 보너스는 보너스 번호 여섯 자리를 모두 맞춘 것(조 상관없음).
 *
 * @param digits 산 번호 여섯 자리(앞자리부터).
 * @param winningDigits 1등 번호 여섯 자리.
 * @param bonusDigits 보너스 번호 여섯 자리. 모르면 null.
 */
fun pensionRank(
    group: Int,
    digits: List<Int>,
    winningGroup: Int,
    winningDigits: List<Int>,
    bonusDigits: List<Int>?,
): Rank {
    if (digits == winningDigits) return if (group == winningGroup) Rank.FIRST else Rank.SECOND
    val trailing =
        digits
            .reversed()
            .zip(winningDigits.reversed())
            .takeWhile { (mine, win) -> mine == win }
            .size
    return when (trailing) {
        5 -> Rank.THIRD
        4 -> Rank.FOURTH
        3 -> Rank.FIFTH
        2 -> Rank.SIXTH
        1 -> Rank.SEVENTH
        else -> if (bonusDigits != null && digits == bonusDigits) Rank.BONUS else Rank.NONE
    }
}
