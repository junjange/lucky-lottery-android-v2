package junjange.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * OS 스위치(iOS UISwitch, Android Material 3 Switch). 템플릿 docs/DESIGN.md 1장: 스위치는 '이동과 틀'.
 *
 * 두 OS 모두 제어형이다. 누르면 [onCheckedChange]로 바라는 값만 알리고, 화면에 보이는 값은 [checked]를 따른다.
 * 알림처럼 권한을 받아야 켜지는 스위치가, 권한을 거부당했는데도 켜진 채로 보이지 않게 하려는 것이다.
 */
@Composable
expect fun PlatformSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
)
