package junjange.core.domain.rule

import kotlin.random.Random

/**
 * 로또 6/45 번호 규칙. 한 게임은 1~45 중 서로 다른 여섯 개다.
 *
 * 예전에는 이 숫자들이 번호 고르기 화면, 사진 인식, 개발용 데이터에 각자 적혀 있었다.
 */
object LottoRules {
    val Numbers: IntRange = 1..45
    const val NUMBERS_PER_GAME = 6

    /** 한 게임이 규칙에 맞는지. */
    fun isValidGame(numbers: List<Int>): Boolean =
        numbers.size == NUMBERS_PER_GAME && numbers.all { it in Numbers } && numbers.distinct().size == NUMBERS_PER_GAME

    /** 자동으로 뽑은 한 게임. 용지처럼 작은 수부터 늘어놓는다. */
    fun randomGame(random: Random = Random): List<Int> = Numbers.shuffled(random).take(NUMBERS_PER_GAME).sorted()
}

/**
 * 연금복권 720+ 번호 규칙. 한 게임은 조(1~5) 하나와 0~9 숫자 여섯 자리다. 같은 숫자가 여러 자리에 와도 된다.
 */
object PensionRules {
    val Groups: IntRange = 1..5
    val Digits: IntRange = 0..9
    const val DIGITS_PER_GAME = 6

    /** 한 게임이 규칙에 맞는지. */
    fun isValidGame(
        group: Int,
        digits: List<Int>,
    ): Boolean = group in Groups && digits.size == DIGITS_PER_GAME && digits.all { it in Digits }

    fun randomGroup(random: Random = Random): Int = Groups.random(random)

    fun randomDigits(random: Random = Random): List<Int> = List(DIGITS_PER_GAME) { Digits.random(random) }
}
