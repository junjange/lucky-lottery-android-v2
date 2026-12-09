package junjange.feature.home

import androidx.compose.runtime.Composable
import junjange.core.ui.platform.IosAdBridge
import junjange.core.ui.platform.IosQrScannerBridge
import junjange.feature.home.resources.Res
import junjange.feature.home.resources.qr_alert_confirm
import junjange.feature.home.resources.qr_not_lottery_message
import junjange.feature.home.resources.qr_not_lottery_title
import kotlinx.cinterop.ExperimentalForeignApi
import org.jetbrains.compose.resources.stringResource
import platform.Foundation.NSURL
import platform.UIKit.UIAlertAction
import platform.UIKit.UIAlertActionStyleDefault
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberQrScanAndOpen(): (() -> Unit)? {
    val scan = IosQrScannerBridge.scan ?: return null
    val notLottery =
        NotLotteryQrText(
            title = stringResource(Res.string.qr_not_lottery_title),
            message = stringResource(Res.string.qr_not_lottery_message),
            confirm = stringResource(Res.string.qr_alert_confirm),
        )
    return {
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

private fun topViewController(): UIViewController? {
    val window =
        UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .flatMap { it.windows.filterIsInstance<UIWindow>() }
            .firstOrNull { it.isKeyWindow() }
    var top = window?.rootViewController
    while (top?.presentedViewController != null) {
        top = top.presentedViewController
    }
    return top
}
