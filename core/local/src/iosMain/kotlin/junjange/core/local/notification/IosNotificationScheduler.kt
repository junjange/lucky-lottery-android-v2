package junjange.core.local.notification

import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

internal class IosNotificationScheduler : NotificationScheduler {
    override fun scheduleLottoNotification() =
        schedule(
            id = LOTTO_ID,
            weekday = SATURDAY,
            hour = LOTTO_NOTIFICATION_HOUR,
            title = "로또 6/45 당첨번호가 나왔어요",
            body = "내 번호가 당첨됐는지 확인해 보세요",
        )

    override fun cancelLottoNotification() = cancel(LOTTO_ID)

    override fun schedulePensionLottoNotification() =
        schedule(
            id = PENSION_LOTTO_ID,
            weekday = THURSDAY,
            hour = PENSION_LOTTO_NOTIFICATION_HOUR,
            title = "연금복권 720+ 당첨번호가 나왔어요",
            body = "내 번호가 당첨됐는지 확인해 보세요",
        )

    override fun cancelPensionLottoNotification() = cancel(PENSION_LOTTO_ID)

    private fun schedule(
        id: String,
        weekday: Long,
        hour: Long,
        title: String,
        body: String,
    ) {
        // 권한은 알림 설정 화면(NotificationRoute)이 스위치를 켜기 전에 받는다. 여기서 다시 물으면
        // 결과를 버리는 두 번째 요청이 될 뿐이다.
        val center = UNUserNotificationCenter.currentNotificationCenter()

        val content =
            UNMutableNotificationContent().apply {
                setTitle(title)
                setBody(body)
                setSound(UNNotificationSound.defaultSound())
            }

        val components =
            NSDateComponents().apply {
                setWeekday(weekday)
                setHour(hour)
                setMinute(0)
            }
        val trigger =
            UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = true)
        val request = UNNotificationRequest.requestWithIdentifier(id, content, trigger)
        center.addNotificationRequest(request, null)
    }

    private fun cancel(id: String) {
        UNUserNotificationCenter
            .currentNotificationCenter()
            .removePendingNotificationRequestsWithIdentifiers(listOf(id))
    }

    private companion object {
        const val LOTTO_ID = "lotto_notification_work"
        const val PENSION_LOTTO_ID = "pension_lotto_notification_work"

        // NSDateComponents weekday: 1 = Sunday … 7 = Saturday
        const val SATURDAY = 7L
        const val THURSDAY = 5L
        const val LOTTO_NOTIFICATION_HOUR = 21L
        const val PENSION_LOTTO_NOTIFICATION_HOUR = 20L
    }
}
