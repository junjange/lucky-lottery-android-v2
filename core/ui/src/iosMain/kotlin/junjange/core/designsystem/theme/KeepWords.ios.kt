package junjange.core.designsystem.theme

private const val WORD_JOINER = '⁠'

private fun Char.isHangul(): Boolean = this in '가'..'힣'

actual fun String.keepWords(): String =
    buildString(length * 2) {
        this@keepWords.forEachIndexed { index, char ->
            if (index > 0 && char.isHangul() && this@keepWords[index - 1].isHangul()) append(WORD_JOINER)
            append(char)
        }
    }
