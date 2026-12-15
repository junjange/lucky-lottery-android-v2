package junjange.feature.mynumber

import junjange.core.domain.model.LottoPick
import junjange.core.domain.model.PensionPick
import junjange.core.domain.rule.LottoRules
import junjange.core.domain.rule.PensionRules

/**
 * 복권 용지 사진에서 읽은 글자(한 줄에 한 덩어리)에서 번호 줄만 골라낸다.
 *
 * 예전에는 모든 줄이 번호여야 통과했다. 그래서 인식 결과 끝에 빈 줄이 하나만 붙어도(iOS Vision),
 * 용지의 "A 자 동"이나 회차·날짜 줄이 하나만 섞여도 전부 실패했고, 사용자에게는 아무 반응이 없었다.
 * 이제는 줄마다 번호 줄인지 보고, 번호 줄만 모은다. 하나도 없으면 빈 목록이다.
 */
object LotteryTicketText {
    /**
     * 로또 6/45 한 줄: 1~45 사이의 서로 다른 두 자리 이하 숫자가 정확히 여섯 개.
     * "A 자 동 03 12 18 24 33 41"처럼 앞에 줄 이름이 붙어도 숫자만 본다.
     */
    fun lottoRows(text: String): List<LottoPick> =
        text.lines().mapNotNull { line ->
            val numbers = NUMBER.findAll(line).map { it.value }.toList()
            val valid =
                numbers.size == LOTTO_SIZE &&
                    numbers.all { it.length <= 2 } &&
                    LottoRules.isValidGame(numbers.map { it.toInt() })
            if (valid) LottoPick(numbers.map { it.toInt() }) else null
        }

    /**
     * 연금복권 720+ 한 줄: 조(1~5) + 여섯 자리(각 0~9) = 숫자 일곱 개.
     * "3조 1 2 3 4 5 6", "3 조 123456"처럼 띄어쓰기가 달라도 같다. 날짜나 바코드 숫자를
     * 잘못 고르지 않도록 '조'가 있거나, 줄 전체가 숫자 일곱 개뿐일 때만 번호 줄로 본다.
     */
    fun pensionRows(text: String): List<PensionPick> =
        text.lines().mapNotNull { line ->
            val compact = line.filterNot { it.isWhitespace() }
            val digits = compact.replace("조", "")
            val looksLikePension = compact.contains('조') || compact.all { it.isDigit() }
            val valid =
                looksLikePension &&
                    digits.length == PENSION_SIZE &&
                    digits.all { it.isDigit() } &&
                    digits.first().digitToInt() in PensionRules.Groups
            if (valid) digits.map { it.digitToInt() }.let { PensionPick(group = it.first(), digits = it.drop(1)) } else null
        }

    private val NUMBER = Regex("""\d+""")
    private const val LOTTO_SIZE = 6
    private const val PENSION_SIZE = 7
}
