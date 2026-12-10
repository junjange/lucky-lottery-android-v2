package junjange.shared

import junjange.core.ui.component.autoPickLotto
import junjange.core.ui.component.autoPickPension
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AutoPickTest {
    private fun lottoSlots(vararg values: Int?) = values.toMutableList()

    private fun flags(vararg values: Boolean) = values.toMutableList()

    @Test
    fun `빈 게임은 여섯 자리를 겹치지 않게 모두 채운다`() {
        repeat(200) { seed ->
            val slots = lottoSlots(null, null, null, null, null, null)
            val auto = flags(false, false, false, false, false, false)

            autoPickLotto(slots, auto, Random(seed))

            val numbers = slots.filterNotNull()
            assertEquals(6, numbers.size)
            assertEquals(6, numbers.toSet().size)
            assertTrue(numbers.all { it in 1..45 })
            assertTrue(auto.all { it })
            assertEquals(numbers.sorted(), numbers)
        }
    }

    @Test
    fun `직접 고른 번호는 두고 빈 자리만 채운다(반자동)`() {
        repeat(200) { seed ->
            val slots = lottoSlots(3, null, 27, null, null, null)
            val auto = flags(false, false, false, false, false, false)

            autoPickLotto(slots, auto, Random(seed))

            val numbers = slots.filterNotNull()
            assertTrue(3 in numbers && 27 in numbers)
            assertEquals(6, numbers.toSet().size)
            assertEquals(numbers.sorted(), numbers)
            // 직접 고른 3과 27만 자동이 아니다.
            assertEquals(numbers.filter { it != 3 && it != 27 }, numbers.filterIndexed { i, _ -> auto[i] })
        }
    }

    @Test
    fun `다 찬 뒤 다시 뽑기는 자동으로 채운 자리만 바꾼다`() {
        repeat(200) { seed ->
            val slots = lottoSlots(3, 10, 27, 30, 40, 45)
            val auto = flags(false, true, false, true, true, true)

            autoPickLotto(slots, auto, Random(seed))

            val numbers = slots.filterNotNull()
            assertTrue(3 in numbers && 27 in numbers)
            assertEquals(6, numbers.toSet().size)
            assertEquals(numbers.sorted(), numbers)
            assertEquals(listOf(false, false), listOf(auto[numbers.indexOf(3)], auto[numbers.indexOf(27)]))
        }
    }

    @Test
    fun `모두 직접 고른 게임은 다시 뽑아도 그대로다`() {
        val slots = lottoSlots(1, 2, 3, 4, 5, 6)
        val auto = flags(false, false, false, false, false, false)

        autoPickLotto(slots, auto, Random(1))

        assertEquals(listOf<Int?>(1, 2, 3, 4, 5, 6), slots)
    }

    @Test
    fun `연금복권은 조와 빈 자리를 채우고 고른 숫자는 둔다`() {
        repeat(200) { seed ->
            val digits = mutableListOf<Int?>(7, null, null, null, null, null)
            val auto = flags(false, false, false, false, false, false)

            val (group, groupAuto) = autoPickPension(null, false, digits, auto, Random(seed))

            assertTrue(group in 1..5)
            assertTrue(groupAuto)
            assertEquals(7, digits[0])
            assertTrue(digits.all { it != null && it in 0..9 })
            assertEquals(listOf(false, true, true, true, true, true), auto)
        }
    }

    @Test
    fun `연금복권 다시 뽑기는 직접 고른 조를 바꾸지 않는다`() {
        repeat(200) { seed ->
            val digits = mutableListOf<Int?>(1, 2, 3, 4, 5, 6)
            val auto = flags(true, true, true, true, true, true)

            val (group, groupAuto) = autoPickPension(4, false, digits, auto, Random(seed))

            assertEquals(4, group)
            assertEquals(false, groupAuto)
        }
    }

    @Test
    fun `연금복권 숫자를 다 골라도 조가 비어 있으면 조만 채운다`() {
        val digits = mutableListOf<Int?>(1, 2, 3, 4, 5, 6)
        val auto = flags(false, false, false, false, false, false)

        val (group, groupAuto) = autoPickPension(null, false, digits, auto, Random(3))

        assertTrue(group in 1..5)
        assertTrue(groupAuto)
        assertEquals(listOf<Int?>(1, 2, 3, 4, 5, 6), digits)
    }
}
