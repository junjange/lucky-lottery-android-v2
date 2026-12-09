package junjange.core.notification

import android.app.Activity
import androidx.annotation.DrawableRes

/**
 * @param appIconRes 알림 오른쪽에 보이는 큰 아이콘(앱 아이콘 비트맵).
 * @param smallIconRes 상태 바와 알림 왼쪽의 작은 아이콘. Android는 이 자리를 모양(알파)만 보고 한 색으로
 *   칠하므로 흰 실루엣 벡터여야 한다. 예전에는 컬러 앱 아이콘을 넣어 회색 네모로 보였다.
 */
data class NotificationConfig(
    val mainActivityClass: Class<out Activity>,
    @DrawableRes val appIconRes: Int,
    @DrawableRes val smallIconRes: Int,
)
