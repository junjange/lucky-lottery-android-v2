package junjange.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import junjange.core.designsystem.components.dialog.LottoTwoButtonDialog
import junjange.core.ui.platform.IosAdBridge
import junjange.core.ui.platform.IosQrScannerBridge
import junjange.core.ui.platform.topViewController
import junjange.feature.home.resources.Res
import junjange.feature.home.resources.camera_denied_close
import junjange.feature.home.resources.camera_denied_message
import junjange.feature.home.resources.camera_denied_open_settings
import junjange.feature.home.resources.camera_denied_title
import junjange.feature.home.resources.qr_alert_confirm
import junjange.feature.home.resources.qr_not_lottery_message
import junjange.feature.home.resources.qr_not_lottery_title
import kotlinx.cinterop.ExperimentalForeignApi
import org.jetbrains.compose.resources.stringResource
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusRestricted
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.Foundation.NSURL
import platform.UIKit.UIAlertAction
import platform.UIKit.UIAlertActionStyleDefault
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberQrScanAndOpen(): (() -> Unit)? {
    val scan = IosQrScannerBridge.scan ?: return null
    var isCameraDeniedDialogShowing by remember { mutableStateOf(false) }

    // 카메라 권한이 이미 거부된 상태면 스캐너를 띄우지 않고 설정으로 가는 길을 안내한다.
    // 예전에는 검은 스캐너 화면 위에 OS 알림 창이 떠서 앱의 다른 알림 창과 모양이 달랐다.
    if (isCameraDeniedDialogShowing) {
        LottoTwoButtonDialog(
            title = stringResource(Res.string.camera_denied_title),
            content = stringResource(Res.string.camera_denied_message),
            confirmText = stringResource(Res.string.camera_denied_open_settings),
            cancelText = stringResource(Res.string.camera_denied_close),
            onConfirm = {
                isCameraDeniedDialogShowing = false
                openUrl(UIApplicationOpenSettingsURLString)
            },
            onCancel = { isCameraDeniedDialogShowing = false },
        )
    }

    val notLottery =
        NotLotteryQrText(
            title = stringResource(Res.string.qr_not_lottery_title),
            message = stringResource(Res.string.qr_not_lottery_message),
            confirm = stringResource(Res.string.qr_alert_confirm),
        )
    return scanOrGuide@{
        if (isCameraDenied()) {
            isCameraDeniedDialogShowing = true
            return@scanOrGuide
        }
        scan { result ->
            // null = 사용자가 닫았거나 카메라를 쓸 수 없음. 광고도 안내도 띄우지 않는다.
            if (result != null) {
                val url = lotteryQrUrlOrNull(result)
                if (url == null) {
                    showNotLotteryQrAlert(notLottery)
                } else {
                    val openScannedUrl = { openUrl(url) }
                    IosAdBridge.showInterstitial?.invoke(openScannedUrl) ?: openScannedUrl()
                }
            }
        }
    }
}

/** 카메라 권한을 이미 거부했거나 기기 정책으로 막혀 있는지. 아직 묻지 않았으면 false(스캐너가 묻는다). */
private fun isCameraDenied(): Boolean {
    val status = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)
    return status == AVAuthorizationStatusDenied || status == AVAuthorizationStatusRestricted
}

@OptIn(ExperimentalForeignApi::class)
private fun openUrl(url: String) {
    val nsUrl = NSURL.URLWithString(url) ?: return
    UIApplication.sharedApplication.openURL(nsUrl, options = emptyMap<Any?, Any?>(), completionHandler = null)
}

private class NotLotteryQrText(
    val title: String,
    val message: String,
    val confirm: String,
)

/** 알림 창은 OS 것을 쓴다(DESIGN.md 1장 '이동과 틀'). */
private fun showNotLotteryQrAlert(text: NotLotteryQrText) {
    val alert =
        UIAlertController.alertControllerWithTitle(
            title = text.title,
            message = text.message,
            preferredStyle = UIAlertControllerStyleAlert,
        )
    alert.addAction(UIAlertAction.actionWithTitle(text.confirm, UIAlertActionStyleDefault, null))
    topViewController()?.presentViewController(alert, animated = true, completion = null)
}
