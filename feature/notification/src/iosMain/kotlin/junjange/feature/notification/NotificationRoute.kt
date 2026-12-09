package junjange.feature.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * NotificationSection의 iOS 래퍼 — UNUserNotificationCenter 알림 인가를 담당한다.
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun NotificationRoute(viewModel: NotificationViewModel) {
    var showPermissionSettingsDialog by remember { mutableStateOf(false) }

    fun requestNotification(onGranted: () -> Unit) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.getNotificationSettingsWithCompletionHandler { settings ->
            dispatch_async(dispatch_get_main_queue()) {
                when (settings?.authorizationStatus) {
                    UNAuthorizationStatusAuthorized,
                    UNAuthorizationStatusProvisional,
                    -> {
                        onGranted()
                    }

                    UNAuthorizationStatusDenied -> {
                        showPermissionSettingsDialog = true
                    }

                    else -> {
                        center.requestAuthorizationWithOptions(
                            UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
                        ) { granted, _ ->
                            dispatch_async(dispatch_get_main_queue()) {
                                if (granted) onGranted() else showPermissionSettingsDialog = true
                            }
                        }
                    }
                }
            }
        }
    }

    // 시스템 설정에서 알림을 끄고 돌아오면 앱 스위치도 끈다. 켜 둔 채로 두면 사용자는 알림이 올 거라
    // 믿지만 오지 않는다. Android도 같은 자리에서 같은 일을 한다.
    LifecycleResumeEffect(Unit) {
        UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler { settings ->
            if (settings?.authorizationStatus == UNAuthorizationStatusDenied) {
                dispatch_async(dispatch_get_main_queue()) {
                    viewModel.setLottoNotification(false)
                    viewModel.setPensionLottoNotification(false)
                }
            }
        }
        onPauseOrDispose {}
    }

    NotificationSection(
        viewModel = viewModel,
        onRequestLottoNotification = {
            requestNotification { viewModel.setLottoNotification(true) }
        },
        onRequestPensionLottoNotification = {
            requestNotification { viewModel.setPensionLottoNotification(true) }
        },
        showPermissionSettingsDialog = showPermissionSettingsDialog,
        onDismissPermissionDialog = { showPermissionSettingsDialog = false },
        onNavigateToSettings = {
            showPermissionSettingsDialog = false
            openAppSettings()
        },
    )
}

private fun openAppSettings() {
    val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
    UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any?>(), completionHandler = null)
}
