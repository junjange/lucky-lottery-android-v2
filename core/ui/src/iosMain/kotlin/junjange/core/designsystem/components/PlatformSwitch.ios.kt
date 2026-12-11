package junjange.core.designsystem.components

import androidx.compose.foundation.layout.size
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
import platform.UIKit.UIColor
import platform.UIKit.UIControlEventValueChanged
import platform.UIKit.UIDevice
import platform.UIKit.UISwitch
import platform.UIKit.accessibilityLabel

/**
 * UISwitch. 템플릿(우주의 법칙) `PlatformControls.ios.kt`와 같다. 누르면 UISwitch가 스스로 넘어가고 바라는 값만
 * 알린다. 화면에 남는 값은 [checked]를 따르므로, 호출하는 쪽은 누른 즉시 상태를 바꾸고 실패하면 되돌린다.
 *
 * 색은 OS 기본(시스템 초록)을 그대로 쓴다. 예전에는 브랜드 초록을 onTintColor로 넣고 다시 그릴 때마다 다시
 * 넣었는데, 넘어가는 애니메이션 도중에 색을 다시 넣으면 iOS 26 Liquid Glass 손잡이 효과가 끊겨 실기기에서
 * 어색하게 보였다. 다시 그릴 때는 값([checked])과, 다크 모드로 바뀐 바탕색만 실제로 달라졌을 때 넣는다.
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
    // UIKit 뷰를 Compose 아래에 두면 그 자리가 뚫려 창 바탕이 보이므로, 놓인 바탕색을 칠한다.
    val background = containerColor.copy(alpha = 1f)
    UIKitView(
        factory = {
            UISwitch().apply {
                backgroundColor = background.toUIColor()
                accessibilityLabel = label
                // 핸들러가 스위치를 직접 잡으면 스위치 → 동작 → 스위치로 서로 잡아 풀리지 않는다. 보낸 쪽(sender)으로 받는다.
                addAction(
                    UIAction.actionWithHandler { action ->
                        (action?.sender as? UISwitch)?.let { change(it.on) }
                    },
                    forControlEvents = UIControlEventValueChanged,
                )
            }
        },
        modifier = modifier.size(width = SwitchSize.first.dp, height = SwitchSize.second.dp),
        update = { switch ->
            // 다크 모드로 바뀌었을 때만 바탕색을 바꾼다. 같은 색을 다시 넣지 않는다.
            val wanted = background.toUIColor()
            if (switch.backgroundColor?.isEqual(wanted) != true) switch.backgroundColor = wanted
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
