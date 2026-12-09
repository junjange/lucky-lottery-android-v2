import SwiftUI
import LuckyLotteryShared
import UserNotifications

@main
struct LuckyLotteryApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate

    init() {
        KoinHelperKt.startKoinApp()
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
