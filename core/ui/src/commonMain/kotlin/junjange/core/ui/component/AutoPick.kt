package junjange.core.ui.component

import kotlin.random.Random

/** 로또 번호 범위. */
private val LottoNumbers = 1..45

/**
 * 번호 고르기 화면의 '자동'. 복권 용지의 자동/반자동과 같다.
 *
 * - 빈 자리가 있으면 빈 자리만 채운다. 하나도 안 골랐으면 자동, 몇 개 골랐으면 반자동이 된다.
 * - 다 찼으면 '다시 뽑기'다. 자동으로 채운 자리만 다시 뽑고 직접 고른 번호는 그대로 둔다.
 *
 * [auto]는 [slots]와 같은 길이로, 그 자리를 자동으로 채웠는지 기억한다.
 * 로또는 한 게임 안에서 번호가 겹치지 않게, 남겨 둔 번호를 빼고 뽑는다.
 *
 * 다 채운 뒤에는 작은 수부터 늘어놓는다(용지, 담은 줄, 당첨번호와 같은 순서). 자동 여부도 번호를 따라 옮긴다.
 * 예전에는 뽑힌 순서대로 33, 18, 30처럼 섞여 보였다.
 */
fun autoPickLotto(
    slots: MutableList<Int?>,
    auto: MutableList<Boolean>,
    random: Random = Random,
) {
    val targets = autoTargets(slots, auto)
    val kept = slots.filterIndexed { index, value -> value != null && index !in targets }.toSet()
    val pool = LottoNumbers.filter { it !in kept }.shuffled(random)
    targets.forEachIndexed { order, index ->
        slots[index] = pool[order]
        auto[index] = true
    }
    if (slots.none { it == null }) {
        val sorted = slots.indices.sortedBy { slots[it] }.map { slots[it] to auto[it] }
        sorted.forEachIndexed { index, (number, isAuto) ->
            slots[index] = number
            auto[index] = isAuto
        }
    }
}

/** 빈 자리가 있으면 빈 자리, 다 찼으면 자동으로 채운 자리. */
private fun autoTargets(
    slots: List<Int?>,
    auto: List<Boolean>,
): List<Int> =
    if (slots.any { it == null }) {
        slots.indices.filter { slots[it] == null }
    } else {
        slots.indices.filter { auto[it] }
    }
