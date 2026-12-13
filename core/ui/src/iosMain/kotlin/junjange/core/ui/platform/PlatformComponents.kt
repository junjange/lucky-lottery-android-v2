package junjange.core.ui.platform

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView

/**
 * 로드 중에는 50pt를 비워 두고(로드된 뒤 아래 내용이 밀리지 않게), 실패하면 자리를 접는다.
 * 예전에는 실패해도 빈 320x50이 남아 홈 제목과 카드 사이가 비어 보였다.
 */
@Composable
actual fun PlatformAdBanner(modifier: Modifier) {
    if (StoreScreenshotMode.enabled) return
    val factory = IosAdBridge.bannerFactory
    var failed by remember { mutableStateOf(false) }
    if (factory != null && !failed) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            UIKitView(
                factory = { factory { failed = true } },
                modifier =
                    Modifier
                        .width(320.dp)
                        .height(50.dp),
            )
        }
    } else {
        Box(modifier = modifier)
    }
}
