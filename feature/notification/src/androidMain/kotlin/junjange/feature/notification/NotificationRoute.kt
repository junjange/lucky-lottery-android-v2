package junjange.feature.notification

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

private enum class NotificationType {
    LOTTO,
    PENSION_LOTTO,
}

/**
 * NotificationSection의 Android 래퍼 — POST_NOTIFICATIONS 런타임 권한 처리를 담당한다.
 */
@Composable
actual fun NotificationRoute(viewModel: NotificationViewModel) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    var pendingNotificationType by remember { mutableStateOf<NotificationType?>(null) }
    var showPermissionSettingsDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { isGranted ->
            // 거부하면 스위치만 끄고 조용히 둔다. 방금 시스템 창에서 거절한 사람에게 바로 다시 묻지 않는다.
            when (pendingNotificationType) {
                NotificationType.LOTTO -> {
                    if (isGranted) viewModel.setLottoNotification(true) else viewModel.showLottoNotification(false)
                }

                NotificationType.PENSION_LOTTO -> {
                    if (isGranted) {
                        viewModel.setPensionLottoNotification(true)
                    } else {
                        viewModel.showPensionLottoNotification(false)
                    }
                }

                null -> {}
            }
            pendingNotificationType = null
        }

    // 시스템에 물을지, 설정으로 안내할지를 스위치를 누른 그 순간에 정한다.
    // '다시 묻지 않음'(두 번 거부)이면 시스템이 창 없이 바로 거부를 돌려준다. 예전에는 그 결과를 받고서야
    // 판단해서 한 번은 아무 반응이 없다가 다음에야 안내가 떴다. 처음 묻는 때와 '다시 묻지 않음'은
    // rationale이 둘 다 false라, 한 번이라도 물었는지를 따로 기억해 둘을 가른다.
    fun askOrGuide(type: NotificationType) {
        if (wasPermissionAsked(context) && !shouldShowPermissionRationale(activity)) {
            when (type) {
                NotificationType.LOTTO -> viewModel.showLottoNotification(false)
                NotificationType.PENSION_LOTTO -> viewModel.showPensionLottoNotification(false)
            }
            showPermissionSettingsDialog = true
        } else {
            markPermissionAsked(context)
            requestNotificationPermission(notificationPermissionLauncher)
        }
    }

    LifecycleResumeEffect(Unit) {
        if (!checkNotificationPermission(context)) {
            viewModel.setLottoNotification(false)
            viewModel.setPensionLottoNotification(false)
        }
        onPauseOrDispose {}
    }

    NotificationSection(
        viewModel = viewModel,
        onRequestLottoNotification = {
            if (checkNotificationPermission(context)) {
                viewModel.setLottoNotification(true)
            } else {
                // 권한을 묻는 동안에도 스위치는 켜 둔다. 허용하면 저장하고, 거부하면 끈다.
                viewModel.showLottoNotification(true)
                pendingNotificationType = NotificationType.LOTTO
                askOrGuide(NotificationType.LOTTO)
            }
        },
        onRequestPensionLottoNotification = {
            if (checkNotificationPermission(context)) {
                viewModel.setPensionLottoNotification(true)
            } else {
                viewModel.showPensionLottoNotification(true)
                pendingNotificationType = NotificationType.PENSION_LOTTO
                askOrGuide(NotificationType.PENSION_LOTTO)
            }
        },
        showPermissionSettingsDialog = showPermissionSettingsDialog,
        onDismissPermissionDialog = { showPermissionSettingsDialog = false },
        onNavigateToSettings = {
            showPermissionSettingsDialog = false
            openAppSettings(context)
        },
    )
}

private fun checkNotificationPermission(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

private fun shouldShowPermissionRationale(activity: android.app.Activity?): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) ?: false
    } else {
        false
    }

private fun requestNotificationPermission(launcher: ActivityResultLauncher<String>) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

private const val PERMISSION_PREFS = "notification_permission"
private const val KEY_ASKED = "post_notifications_asked"

private fun wasPermissionAsked(context: Context): Boolean =
    context.getSharedPreferences(PERMISSION_PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ASKED, false)

private fun markPermissionAsked(context: Context) {
    context
        .getSharedPreferences(PERMISSION_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_ASKED, true)
        .apply()
}

private fun openAppSettings(context: Context) {
    val intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
    context.startActivity(intent)
}
