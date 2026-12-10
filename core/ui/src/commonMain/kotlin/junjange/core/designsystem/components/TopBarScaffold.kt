package junjange.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import junjange.core.ui.component.EdgeFade
import junjange.core.ui.resources.Res
import junjange.core.ui.resources.close
import junjange.core.ui.resources.ic_chevron_left
import junjange.core.ui.resources.navigate_back
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/*
 * 상단 바. compose-multiplatform-template의 `TopBarScaffold.kt`, `ScreenTopBar.kt`를 옮겼다.
 *
 * - iOS: 시스템 내비게이션 바(Liquid Glass)를 쓴다. 화면을 띄운 Swift가 [LocalSystemTopBar]를 넣어 주면,
 *   이 화면은 제목과 오른쪽 버튼만 알려 주고 아무것도 그리지 않는다. 뒤로 가기는 시스템 버튼과 스와이프다.
 * - Android: Material 3 CenterAlignedTopAppBar를 위에 고정하고 pinnedScrollBehavior를 단다. 내용이 바 밑으로
 *   스크롤되면 바 색이 바뀌어 경계가 생긴다(Material 기본 동작).
 *
 * 제목은 두 OS 모두 17 SemiBold다. Material 기본 22는 화면 안의 큰 제목보다 커 보인다(템플릿 docs/DESIGN.md 3장).
 */

/** 상단 바 왼쪽 버튼: 한 화면 뒤로, 또는 아래에서 올라온 화면 닫기. */
enum class TopBarNav { Back, Close }

/** 상단 바 오른쪽 글자 버튼("저장", "생성" 등). */
class TopBarAction(
    val label: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/** 지금 그리는 화면의 OS 상단 바(iOS 내비게이션 바). Swift가 구현해 [LocalSystemTopBar]로 넣는다. */
interface SystemTopBar {
    fun show(
        title: String,
        nav: TopBarNav,
        onNav: () -> Unit,
        action: TopBarAction?,
    )
}

val LocalSystemTopBar = staticCompositionLocalOf<SystemTopBar?> { null }

/**
 * 상단 바가 있는 화면. [content]는 받은 `top`만큼을 자기 스크롤 영역 **안쪽** 위에 비워 둔다. 그래야 iOS에서
 * 스크롤된 내용이 반투명한 바 밑으로 지나간다. Android는 바가 위에 따로 있어 `top`이 0이다.
 *
 * @param scrollsUnderBar 내용이 바 밑으로 스크롤되지 않는 화면이면 false. iOS 그라데이션을 깔지 않고
 *   Android 바도 색을 바꾸지 않는다.
 * @param pageColor 화면 바탕색. 상단 바와 iOS 그라데이션도 이 색을 쓴다(기본은 앱의 회색 바탕).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarScaffold(
    title: String,
    nav: TopBarNav,
    onNav: () -> Unit,
    modifier: Modifier = Modifier,
    action: TopBarAction? = null,
    scrollsUnderBar: Boolean = true,
    pageColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable BoxScope.(top: Dp) -> Unit,
) {
    val system = LocalSystemTopBar.current
    if (system != null) {
        SystemTopBarEffect(system, title, nav, onNav, action)
        // 내비게이션 바 아래에서는 statusBars 위 여백이 바 아래 끝까지 닿는다.
        val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        Box(modifier.fillMaxSize().background(pageColor)) {
            content(top)
            if (scrollsUnderBar) EdgeFade(top, fromTop = true, modifier = Modifier.align(Alignment.TopCenter), color = pageColor)
        }
        return
    }

    val behavior = if (scrollsUnderBar) TopAppBarDefaults.pinnedScrollBehavior() else null
    val scrolling = behavior?.let { Modifier.nestedScroll(it.nestedScrollConnection) } ?: Modifier
    Column(modifier.fillMaxSize().background(pageColor).then(scrolling)) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = title,
                    style =
                        MaterialTheme.typography.titleMedium.copy(
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            navigationIcon = {
                LottoIconButton(onClick = onNav) {
                    if (nav == TopBarNav.Close) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = stringResource(Res.string.close))
                    } else {
                        Icon(
                            painter = painterResource(Res.drawable.ic_chevron_left),
                            contentDescription = stringResource(Res.string.navigate_back),
                        )
                    }
                }
            },
            actions = {
                if (action != null) {
                    LottoTextButton(onClick = action.onClick, enabled = action.enabled) {
                        Text(text = action.label, style = MaterialTheme.typography.titleMedium)
                    }
                }
            },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = pageColor,
                    scrolledContainerColor = pageColor,
                ),
            scrollBehavior = behavior,
        )
        Box(Modifier.fillMaxWidth().weight(1f)) { content(0.dp) }
    }
}

/** 시스템 바에 제목과 버튼을 알린다. 콜백은 늘 최신 것을 부르도록 감싼다. */
@Composable
private fun SystemTopBarEffect(
    system: SystemTopBar,
    title: String,
    nav: TopBarNav,
    onNav: () -> Unit,
    action: TopBarAction?,
) {
    val latestNav by rememberUpdatedState(onNav)
    val latestAction by rememberUpdatedState(action?.onClick)
    SideEffect {
        system.show(
            title = title,
            nav = nav,
            onNav = { latestNav() },
            action = action?.let { TopBarAction(it.label, it.enabled) { latestAction?.invoke() } },
        )
    }
}
