package junjange.core.ui.platform

import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowLevelNormal
import platform.UIKit.UIWindowScene

/** 지금 맨 위에 떠 있는 뷰 컨트롤러. 알림 창처럼 Kotlin이 직접 띄우는 UIKit 화면의 출발점이다. */
fun topViewController(): UIViewController? {
    val window =
        UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .flatMap { it.windows.filterIsInstance<UIWindow>() }
            // key window가 아니라 메인 창을 쓴다. Compose 시트·대화상자가 떠 있으면 그 창이 key window가
            // 되어, 거기에 띄운 화면이 시트와 함께 사라진다(AdBridge.swift rootViewController와 같은 규칙).
            .firstOrNull { !it.hidden && it.windowLevel == UIWindowLevelNormal }
    var top = window?.rootViewController
    while (top?.presentedViewController != null) {
        top = top.presentedViewController
    }
    return top
}
