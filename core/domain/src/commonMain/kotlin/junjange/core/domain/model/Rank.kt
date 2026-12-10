package junjange.core.domain.model

/**
 * 산 번호의 등수. 추첨 전이면 등수가 없다(null).
 *
 * 로또 6/45는 1~5등, 연금복권 720+는 1~7등과 보너스가 있다. 이름은 저장·비교에 쓰이므로 바꾸지 않는다.
 */
enum class Rank {
    FIRST,
    SECOND,
    THIRD,
    FOURTH,
    FIFTH,
    SIXTH,
    SEVENTH,
    BONUS,
    NONE,
}
