package junjange.feature.setting

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSBundle
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

/**
 * App Store Connect > 앱 정보의 Apple ID(숫자).
 *
 * 리뷰 버튼은 `SKStoreReviewController.requestReview`를 쓰지 않는다. 그 창은 1년에 세 번까지만 뜨고
 * 시스템이 건너뛰어도 알려 주지 않아서, 사용자가 누른 버튼에 걸면 아무 반응 없는 버튼이 된다(Apple HIG).
 * 대신 App Store의 리뷰 쓰기 화면을 연다.
 */
private const val APP_STORE_ID = ""

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberSettingActions(): SettingActions =
    remember {
        val open: (String) -> Unit = { url ->
            NSURL.URLWithString(url)?.let {
                UIApplication.sharedApplication.openURL(it, options = emptyMap<Any?, Any?>(), completionHandler = null)
            }
        }
        SettingActions(
            openUrl = open,
            openReview = {
                if (APP_STORE_ID.isNotEmpty()) {
                    open("https://apps.apple.com/app/id$APP_STORE_ID?action=write-review")
                }
            },
            versionName =
                NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "",
        )
    }
