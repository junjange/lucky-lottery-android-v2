package junjange.core.designsystem.theme

import androidx.compose.ui.text.style.LineBreak

/** iOS는 QA에서 단어 가운데 줄바꿈이 보이지 않아 지금 동작(기본값)을 그대로 둔다. */
internal actual val KoreanLineBreak: LineBreak = LineBreak.Unspecified
