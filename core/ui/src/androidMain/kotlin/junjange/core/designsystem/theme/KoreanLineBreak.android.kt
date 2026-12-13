package junjange.core.designsystem.theme

import androidx.compose.ui.text.style.LineBreak

/** 어절 단위(Phrase) 줄바꿈은 Android 13 이상에서 동작하고, 그 아래에서는 기본 동작으로 돌아간다. */
internal actual val KoreanLineBreak: LineBreak =
    LineBreak(
        strategy = LineBreak.Strategy.HighQuality,
        strictness = LineBreak.Strictness.Normal,
        wordBreak = LineBreak.WordBreak.Phrase,
    )
