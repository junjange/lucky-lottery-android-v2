package junjange.core.designsystem.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * OS 스위치(iOS UISwitch, Android Material 3 Switch). 템플릿 docs/DESIGN.md 1장: 스위치는 '이동과 틀'.
 *
 * 두 OS 모두 제어형이다. 누르면 [onCheckedChange]로 바라는 값만 알리고, 화면에 보이는 값은 [checked]를 따른다.
 * 알림처럼 권한을 받아야 켜지는 스위치가, 권한을 거부당했는데도 켜진 채로 보이지 않게 하려는 것이다.
 *
 * @param label 화면 낭독기가 읽을 스위치 이름(설정 이름). 옆에 글자가 있어도 스위치 자체에는 이름이 없어서
 *   "스위치, 꺼짐"으로만 읽혔다.
 * @param containerColor 스위치가 놓인 면의 색. iOS UISwitch는 UIKit 뷰라 자기 자리를 이 색으로 칠한다.
 */
@Composable
expect fun PlatformSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
)
