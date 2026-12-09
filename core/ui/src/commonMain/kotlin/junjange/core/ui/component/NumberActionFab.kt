package junjange.core.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import junjange.core.designsystem.components.LottoExtendedFloatingActionButton
import junjange.core.ui.resources.Res
import junjange.core.ui.resources.addition
import junjange.core.ui.resources.baseline_edit_24
import junjange.core.ui.resources.delete_numbers
import junjange.core.ui.resources.ic_delete
import junjange.core.ui.resources.ic_photo
import junjange.core.ui.resources.load_photo
import junjange.core.ui.resources.write_directly
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 번호 관리 FAB. 누르면 동작 목록을 연다.
 *
 * 목록은 OS 것을 쓴다(템플릿 docs/DESIGN.md 1장, 메뉴는 '이동과 틀'). iOS는 FAB에서 바로 펼쳐지는
 * 시스템 메뉴(UIMenu), Android는 Material 3 바텀시트다. 예전에는 iOS에서도 Material 바텀시트가 떴다.
 *
 * @param expanded 라벨을 함께 보여줄지. 스크롤을 내리면 아이콘만 남겨 목록을 가리지 않는다.
 * @param deleteEnabled 지울 번호가 있는지. 없을 때도 열리면 아무것도 없는 삭제 모드에 들어가서
 *   취소를 눌러야만 빠져나올 수 있었다.
 */
@Composable
fun NumberActionFab(
    expanded: Boolean,
    deleteEnabled: Boolean,
    onEditClicked: () -> Unit,
    onGalleryClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(Res.string.addition)
    val actions =
        listOf(
            MenuAction(
                title = stringResource(Res.string.write_directly),
                icon = painterResource(Res.drawable.baseline_edit_24),
                systemImage = "square.and.pencil",
                onClick = onEditClicked,
            ),
            MenuAction(
                title = stringResource(Res.string.load_photo),
                icon = painterResource(Res.drawable.ic_photo),
                systemImage = "photo",
                onClick = onGalleryClicked,
            ),
            // 삭제는 추가와 성격이 달라 떼어 놓고, 되돌릴 수 없는 동작으로 표시한다.
            MenuAction(
                title = stringResource(Res.string.delete_numbers),
                icon = painterResource(Res.drawable.ic_delete),
                systemImage = "trash",
                onClick = onDeleteClicked,
                enabled = deleteEnabled,
                destructive = true,
            ),
        )

    PlatformActionMenu(title = title, actions = actions, modifier = modifier) { open ->
        LottoExtendedFloatingActionButton(
            onClick = open,
            expanded = expanded,
            icon = { Icon(imageVector = Icons.Filled.Add, contentDescription = title) },
            text = { Text(text = title) },
        )
    }
}

/**
 * 동작 목록의 한 줄.
 *
 * @param icon Android 시트에 그리는 아이콘.
 * @param systemImage iOS 메뉴에 쓰는 SF Symbol 이름. 시스템 메뉴는 시스템 아이콘을 쓴다.
 * @param destructive 되돌릴 수 없는 동작. 앞의 항목과 떼어 놓고 빨갛게 표시한다.
 */
class MenuAction(
    val title: String,
    val icon: Painter,
    val systemImage: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val destructive: Boolean = false,
)

/**
 * [content]가 받은 `open`을 부르면(Android) 또는 [content]를 누르면(iOS) [actions] 목록을 연다.
 * iOS는 시스템 메뉴 버튼이 [content] 위를 덮어 누름을 받는다.
 */
@Composable
internal expect fun PlatformActionMenu(
    title: String,
    actions: List<MenuAction>,
    modifier: Modifier,
    content: @Composable (open: () -> Unit) -> Unit,
)
