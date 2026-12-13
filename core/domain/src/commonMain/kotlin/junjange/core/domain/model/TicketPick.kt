package junjange.core.domain.model

import junjange.core.domain.rule.LottoRules
import junjange.core.domain.rule.PensionRules

/**
 * 사용자가 고르거나 용지 사진에서 읽은 한 게임. 번호 담기 화면과 사진 인식이 만들고, 내 번호 화면이 저장한다.
 *
 * 예전에는 `List<List<String>>`로 오갔다. 로또인지 연금복권인지, 연금복권의 첫 칸이 조인지를 타입이 알려 주지
 * 않았고, 저장할 때 문자열을 다시 숫자로 바꿨다. 이제는 만들 때 규칙을 확인하므로 받는 쪽은 검사하지 않는다.
 */
sealed class TicketPick

/** 로또 6/45 한 게임: 1~45의 서로 다른 번호 여섯 개. */
data class LottoPick(
    val numbers: List<Int>,
) : TicketPick() {
    init {
        require(LottoRules.isValidGame(numbers)) { "로또 번호가 규칙에 맞지 않는다: $numbers" }
    }
}

/** 연금복권 720+ 한 게임: 조(1~5)와 0~9 여섯 자리. */
data class PensionPick(
    val group: Int,
    val digits: List<Int>,
) : TicketPick() {
    init {
        require(PensionRules.isValidGame(group, digits)) { "연금복권 번호가 규칙에 맞지 않는다: $group / $digits" }
    }
}
