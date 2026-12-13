package junjange.core.designsystem.theme

/**
 * 한국어 문장이 단어 가운데에서 줄바뀌지 않게 한다. 안내, 알림 창, 결과 화면처럼 여러 줄이 되는 문장에 쓴다.
 *
 * Android는 글자 단계의 어절 단위 줄바꿈([KoreanLineBreak])이 맡아 그대로 돌려준다.
 * iOS는 그 설정이 없고 한글을 글자마다 끊을 수 있는 것으로 봐서 "허/용해 주세요"처럼 끊겼다.
 * 한 단어 안의 한글 사이에 끊지 말라는 보이지 않는 문자(U+2060 WORD JOINER)를 넣는다.
 */
expect fun String.keepWords(): String
