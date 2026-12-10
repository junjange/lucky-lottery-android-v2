package junjange.core.designsystem.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.UIKit.UIAction
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationState
import platform.UIKit.UIColor
import platform.UIKit.UIControlEventValueChanged
import platform.UIKit.UIDevice
import platform.UIKit.UISwitch
import platform.UIKit.accessibilityLabel
import platform.darwin.DISPATCH_TIME_NOW
import platform.darwin.dispatch_after
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_time

/**
 * UISwitch. 템플릿 `PlatformControls.ios.kt`를 옮겼다. 다른 점은 제어형이라는 것:
 * 화면에 남는 값은 늘 [checked]를 따른다.
 *
 * 누르면 UISwitch가 스스로 넘어가는 것은 그대로 두고 바라는 값만 알린다. 상태가 따라오면 그대로이고,
 * 따라오지 않으면(권한 거부 등) 잠깐 뒤 [checked]로 애니메이션과 함께 되돌린다.
 * 예전에는 누르는 순간 원래 값으로 애니메이션 없이 되돌렸다가 상태가 바뀐 뒤 다시 넘겨서, 한 번 튕긴 뒤
 * 넘어가는 깜빡임이 보였다. iOS 26 스위치는 누르는 동안 손잡이가 늘어나는 효과가 있어 더 어색했다.
 */
@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
actual fun PlatformSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier,
    containerColor: Color,
) {
    val change by rememberUpdatedState(onCheckedChange)
    val current by rememberUpdatedState(checked)
    // UIKit 뷰를 Compose 아래에 두면 그 자리가 뚫려 창 바탕이 보이므로, 놓인 바탕색을 칠한다.
    val background = containerColor
    val tint = MaterialTheme.colorScheme.primary
    UIKitView(
        factory = {
            UISwitch().apply {
                backgroundColor = background.toUIColor()
                onTintColor = tint.toUIColor()
                accessibilityLabel = label
                // 핸들러가 스위치를 직접 잡으면 스위치 → 동작 → 스위치로 서로 잡아 풀리지 않는다. 보낸 쪽(sender)으로 받는다.
                addAction(
                    UIAction.actionWithHandler { action ->
                        val switch = action?.sender as? UISwitch ?: return@actionWithHandler
                        change(switch.on)
                        settleLater(switch) { current }
                    },
                    forControlEvents = UIControlEventValueChanged,
                )
            }
        },
        modifier = modifier.size(width = SwitchSize.first.dp, height = SwitchSize.second.dp),
        update = { switch ->
            switch.backgroundColor = background.toUIColor()
            // 다크 모드를 바꾸면 브랜드 초록 톤도 바뀌므로 다시 넣는다.
            switch.onTintColor = tint.toUIColor()
            switch.accessibilityLabel = label
            if (switch.on != checked) switch.setOn(checked, animated = true)
        },
        // 스위치의 터치는 스위치가 받는다. 줄도 누를 수 있으면 한 번 눌러 두 번 바뀐다.
        properties =
            UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                isNativeAccessibilityEnabled = true,
            ),
    )
}

/**
 * 잠깐 뒤 화면의 값이 바라는 값([current])과 다르면 애니메이션으로 되돌린다. 상태가 바로 따라오면 그 사이
 * update가 같은 값으로 맞춰 두어 아무 일도 없다.
 *
 * 시스템 권한 창이 떠 있는 동안(앱이 비활성)에는 기다린다. 예전에는 알림을 처음 켤 때 권한 창이 뜬 사이
 * 스위치가 꺼졌다가, '허용'을 누르면 다시 켜지며 튀었다.
 */
private fun settleLater(
    switch: UISwitch,
    attemptsLeft: Int = MAX_SETTLE_ATTEMPTS,
    current: () -> Boolean,
) {
    dispatch_after(dispatch_time(DISPATCH_TIME_NOW, SETTLE_DELAY_NANOS), dispatch_get_main_queue()) {
        val inactive = UIApplication.sharedApplication.applicationState != UIApplicationState.UIApplicationStateActive
        if (inactive && attemptsLeft > 0) {
            settleLater(switch, attemptsLeft - 1, current)
            return@dispatch_after
        }
        val wanted = current()
        if (switch.on != wanted) switch.setOn(wanted, animated = true)
    }
}

private fun Color.toUIColor(): UIColor =
    UIColor(red = red.toDouble(), green = green.toDouble(), blue = blue.toDouble(), alpha = alpha.toDouble())

/**
 * 이 iOS 버전의 스위치 크기(pt). 화면에 아직 없는 스위치는 예전 51 x 31을 알려 주지만,
 * iOS 26 Liquid Glass 스위치는 63 x 28이라 51 폭 상자에서는 오른쪽이 잘렸다(템플릿에서 찾은 함정).
 */
private val SwitchSize: Pair<Float, Float> by lazy {
    val major =
        UIDevice.currentDevice.systemVersion
            .substringBefore('.')
            .toIntOrNull() ?: 0
    if (major >= LIQUID_GLASS_IOS) 63f to 28f else 51f to 31f
}

private const val LIQUID_GLASS_IOS = 26

/** 누른 뒤 상태가 따라왔는지 확인하기까지 기다리는 시간. 넘어가는 애니메이션이 끝날 즈음이다. */
private const val SETTLE_DELAY_NANOS = 350_000_000L

/** 앱이 비활성인 동안 기다리는 최대 횟수(약 20초). 백그라운드로 가도 끝없이 확인하지 않게 한다. */
private const val MAX_SETTLE_ATTEMPTS = 60
