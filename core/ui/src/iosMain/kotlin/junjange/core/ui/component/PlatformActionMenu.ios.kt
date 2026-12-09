package junjange.core.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import platform.UIKit.UIAction
import platform.UIKit.UIButton
import platform.UIKit.UIButtonTypeCustom
import platform.UIKit.UIColor
import platform.UIKit.UIImage
import platform.UIKit.UIMenu
import platform.UIKit.UIMenuElementAttributesDestructive
import platform.UIKit.UIMenuElementAttributesDisabled
import platform.UIKit.UIMenuOptionsDisplayInline
import platform.UIKit.accessibilityLabel

/**
 * iOS: [content]는 Compose가 그리고, 그 위를 투명한 시스템 버튼이 덮어 누르면 시스템 메뉴(UIMenu)가 펼쳐진다.
 * 템플릿 `PlatformControls.ios.kt`(PlatformMenu)와 같은 방식이다. 되돌릴 수 없는 항목은 따로 묶어 아래에 둔다.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal actual fun PlatformActionMenu(
    title: String,
    actions: List<MenuAction>,
    modifier: Modifier,
    content: @Composable (open: () -> Unit) -> Unit,
) {
    Box(modifier) {
        content {}
        UIKitView(
            factory = {
                UIButton.buttonWithType(UIButtonTypeCustom).apply {
                    backgroundColor = UIColor.clearColor
                    showsMenuAsPrimaryAction = true
                }
            },
            modifier = Modifier.matchParentSize(),
            update = { button ->
                button.accessibilityLabel = title
                button.menu = buildMenu(title, actions)
            },
            properties =
                UIKitInteropProperties(
                    interactionMode = UIKitInteropInteractionMode.NonCooperative,
                    isNativeAccessibilityEnabled = true,
                    placedAsOverlay = true,
                ),
        )
    }
}

private fun buildMenu(
    title: String,
    actions: List<MenuAction>,
): UIMenu {
    fun element(action: MenuAction): UIAction =
        UIAction
            .actionWithTitle(
                title = action.title,
                image = UIImage.systemImageNamed(action.systemImage),
                identifier = null,
            ) { _ -> action.onClick() }
            .apply {
                var attrs = 0uL
                if (action.destructive) attrs = attrs or UIMenuElementAttributesDestructive
                if (!action.enabled) attrs = attrs or UIMenuElementAttributesDisabled
                attributes = attrs
            }

    val normal = actions.filterNot { it.destructive }.map(::element)
    val destructive = actions.filter { it.destructive }.map(::element)
    val children =
        buildList<Any> {
            add(UIMenu.menuWithTitle(title = "", image = null, identifier = null, options = UIMenuOptionsDisplayInline, children = normal))
            if (destructive.isNotEmpty()) {
                add(
                    UIMenu.menuWithTitle(
                        title = "",
                        image = null,
                        identifier = null,
                        options = UIMenuOptionsDisplayInline,
                        children = destructive,
                    ),
                )
            }
        }
    return UIMenu.menuWithTitle(title = title, children = children)
}
