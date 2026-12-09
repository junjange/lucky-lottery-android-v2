package junjange.core.designsystem.components.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import junjange.core.ui.platform.topViewController
import platform.UIKit.UIAlertAction
import platform.UIKit.UIAlertActionStyleCancel
import platform.UIKit.UIAlertActionStyleDefault
import platform.UIKit.UIAlertActionStyleDestructive
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert

@Composable
internal actual fun PlatformAlertDialog(
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    destructive: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    val confirm by rememberUpdatedState(onConfirm)
    val cancel by rememberUpdatedState(onCancel)

    DisposableEffect(title, message, confirmText, cancelText, destructive) {
        var answered = false
        val alert = UIAlertController.alertControllerWithTitle(title, message, UIAlertControllerStyleAlert)
        alert.addAction(
            UIAlertAction.actionWithTitle(cancelText, UIAlertActionStyleCancel) { _ ->
                answered = true
                cancel()
            },
        )
        alert.addAction(
            UIAlertAction.actionWithTitle(
                confirmText,
                if (destructive) UIAlertActionStyleDestructive else UIAlertActionStyleDefault,
            ) { _ ->
                answered = true
                confirm()
            },
        )
        topViewController()?.presentViewController(alert, animated = true, completion = null)

        onDispose {
            // 버튼이 아니라 화면 상태로 닫힌 경우(다른 곳에서 숨김)에만 직접 내린다.
            if (!answered) alert.presentingViewController?.dismissViewControllerAnimated(true, completion = null)
        }
    }
}
