package junjange.core.ui.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 광고 배너. Android는 AdMob AdView, iOS는 Swift가 주입한 GADBannerView([IosAdBridge]).
 * [StoreScreenshotMode]가 켜져 있으면 아무것도 그리지 않는다.
 */
@Composable
expect fun PlatformAdBanner(modifier: Modifier)

/**
 * 스토어 스크린샷 모드. 켜면 광고 배너와 개발용 메뉴를 숨긴다(디버그 빌드의 테스트 광고가 찍히지 않게).
 * 디버그 빌드에서만 켤 수 있다: Android 인텐트 값 store_screenshots, iOS 실행 인자 -StoreScreenshots.
 * 더미 데이터는 이 모드 없이 켠 앱의 설정 > 개발용에서 먼저 넣는다.
 */
object StoreScreenshotMode {
    var enabled: Boolean = false
}
