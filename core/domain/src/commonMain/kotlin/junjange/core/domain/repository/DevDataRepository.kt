package junjange.core.domain.repository

/**
 * 개발용 데이터. 디버그 빌드의 설정 화면에서만 부른다(스토어 스크린샷, 화면 확인용).
 */
interface DevDataRepository {
    /** 저장된 내 번호를 모두 지우고, 지난 회차 당첨과 낙첨, 추첨 전 회차가 섞인 예시 번호를 넣는다. */
    suspend fun replaceWithDummyData(): Result<Unit>
}
