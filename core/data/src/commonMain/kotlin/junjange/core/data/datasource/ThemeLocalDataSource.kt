package junjange.core.data.datasource

interface ThemeLocalDataSource {
    /** 저장된 화면 테마 이름. 저장한 적이 없으면 null. 첫 화면 전에 읽으므로 바로 돌려준다. */
    fun getThemeMode(): String?

    suspend fun saveThemeMode(name: String): Result<Unit>
}
