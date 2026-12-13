import CoreText
import SwiftUI
import LuckyLotteryShared
import UserNotifications

@main
struct LuckyLotteryApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate

    init() {
        AppFonts.registerAndApply()
        KoinHelperKt.startKoinApp()
        #if DEBUG
        // 스토어 스크린샷용: xcrun simctl launch <기기> <번들> -StoreScreenshots
        if ProcessInfo.processInfo.arguments.contains("-StoreScreenshots") {
            StoreScreenshotMode.shared.enabled = true
        }
        #endif
        AdBridgeSetup.register()
        QrScannerBridgeSetup.register()
        PhotoPickerBridgeSetup.register()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

/// 알림 센터의 delegate는 앱이 뜨는 동안(didFinishLaunching이 끝나기 전) 정해야 한다.
/// 그래야 알림을 눌러 앱을 연 경우도 이 delegate가 받는다.
final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        UNUserNotificationCenter.current().delegate = self
        return true
    }

    /// 앱을 쓰는 중에 온 알림도 배너로 보인다. delegate가 없으면 iOS는 앞에 떠 있는 앱의 알림을
    /// 아무 표시 없이 버린다(토요일 밤 9시에 앱을 보고 있던 사람은 발표 알림을 못 받았다).
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .list, .sound])
    }
}

/// 시스템 바(탭 바, 내비게이션 바)의 글자에도 앱 글꼴(Pretendard)을 입힌다. 바 자체는 OS 것 그대로다.
/// 템플릿 docs/DESIGN.md 4장 iOS: Compose 리소스의 글꼴은 UIKit에 저절로 등록되지 않으므로 직접 등록하고,
/// appearance에서 글꼴만 바꾼다. 새 UINavigationBarAppearance/UITabBarAppearance를 만들어 넣으면
/// 배경과 Liquid Glass까지 바뀌므로 쓰지 않는다.
enum AppFonts {
    static func registerAndApply() {
        let folder = Bundle.main.resourceURL?
            .appendingPathComponent("compose-resources/composeResources/junjange.core.ui.resources/font")
        if let folder,
           let files = try? FileManager.default.contentsOfDirectory(at: folder, includingPropertiesForKeys: nil) {
            for url in files where url.pathExtension == "otf" {
                CTFontManagerRegisterFontsForURL(url as CFURL, .process, nil)
            }
        }

        // 등록에 실패하면(경로가 바뀌는 등) 시스템 글꼴 그대로 둔다.
        guard let tab = UIFont(name: "Pretendard-Medium", size: 10),
              let title = UIFont(name: "Pretendard-SemiBold", size: 17),
              let button = UIFont(name: "Pretendard-Medium", size: 17)
        else { return }

        UITabBarItem.appearance().setTitleTextAttributes([.font: tab], for: .normal)
        UITabBarItem.appearance().setTitleTextAttributes([.font: tab], for: .selected)
        UINavigationBar.appearance().titleTextAttributes = [.font: title]
        UIBarButtonItem.appearance().setTitleTextAttributes([.font: button], for: .normal)
        UIBarButtonItem.appearance().setTitleTextAttributes([.font: button], for: .highlighted)
        UIBarButtonItem.appearance().setTitleTextAttributes([.font: button], for: .disabled)
    }
}
