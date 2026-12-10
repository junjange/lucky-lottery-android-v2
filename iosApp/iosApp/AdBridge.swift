import Foundation
import GoogleMobileAds
import LuckyLotteryShared
import UIKit

/// AdMob 광고 단위 설정. 실제 값은 Configuration/{Debug,Release}.xcconfig에 있고,
/// Info.plist를 거쳐 번들에 주입된다(Debug는 Google 테스트 ID, Release는 iOS 전용 ID).
enum AdConfig {
    static let bannerAdUnitID = infoPlistString("BannerAdUnitID")
    static let interstitialAdUnitID = infoPlistString("InterstitialAdUnitID")

    private static func infoPlistString(_ key: String) -> String {
        Bundle.main.object(forInfoDictionaryKey: key) as? String ?? ""
    }
}

/// Kotlin(core/ui iosMain)의 IosAdBridge에 실제 광고 구현을 주입한다.
enum AdBridgeSetup {
    static func register() {
        MobileAds.shared.start(completionHandler: nil)

        IosAdBridge.shared.bannerFactory = { onFailed in
            let banner = BannerView(adSize: AdSizeBanner)
            banner.backgroundColor = .clear
            banner.adUnitID = AdConfig.bannerAdUnitID
            banner.rootViewController = rootViewController()
            let delegate = BannerLoadDelegate(onFailed: { onFailed() })
            banner.delegate = delegate
            // BannerView.delegate는 weak라 배너가 살아 있는 동안 delegate를 붙잡아 둔다.
            objc_setAssociatedObject(banner, &BannerLoadDelegate.key, delegate, .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
            banner.load(Request())
            return banner
        }

        InterstitialAdManager.shared.preload()
        IosAdBridge.shared.showInterstitial = { onDismissed in
            InterstitialAdManager.shared.show(onDismissed: {
                onDismissed()
            })
        }
    }

    /// 앱 메인 창에서 맨 위에 떠 있는 화면. 광고·사진 피커·카메라를 여기서 띄운다.
    ///
    /// key window를 쓰지 않는다. Compose 바텀시트·대화상자는 iOS에서 자기 창을 따로 띄우고
    /// 떠 있는 동안 그 창이 key window가 된다. 시트에서 '사진으로 불러오기'를 고르면 피커가
    /// 곧 닫힐 시트 창 위에 붙었다가 시트와 함께 사라져서 아무 일도 일어나지 않았다.
    /// 메인 창은 앱이 처음 만든 보통 높이(normal level)의 창이다.
    static func rootViewController() -> UIViewController? {
        var top = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap { $0.windows }
            .first { !$0.isHidden && $0.windowLevel == .normal }?
            .rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }
}

/// 배너 로드 실패를 Kotlin에 알린다(배너 자리를 접는다).
private final class BannerLoadDelegate: NSObject, BannerViewDelegate {
    static var key: UInt8 = 0
    private let onFailed: () -> Void

    init(onFailed: @escaping () -> Void) {
        self.onFailed = onFailed
    }

    func bannerView(_ bannerView: BannerView, didFailToReceiveAdWithError error: Error) {
        onFailed()
    }
}

/// 전면광고 로드/표시 관리. 광고가 닫히면 onDismissed를 호출하고 다음 광고를 미리 로드한다.
final class InterstitialAdManager: NSObject, FullScreenContentDelegate {
    static let shared = InterstitialAdManager()

    private var interstitial: InterstitialAd?
    private var onDismissed: (() -> Void)?

    func preload() {
        InterstitialAd.load(
            with: AdConfig.interstitialAdUnitID,
            request: Request()
        ) { [weak self] ad, _ in
            ad?.fullScreenContentDelegate = self
            self?.interstitial = ad
        }
    }

    func show(onDismissed: @escaping () -> Void) {
        guard let ad = interstitial, let root = AdBridgeSetup.rootViewController() else {
            onDismissed()
            preload()
            return
        }
        self.onDismissed = onDismissed
        ad.present(from: root)
    }

    func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) {
        interstitial = nil
        let callback = onDismissed
        onDismissed = nil
        preload()
        callback?()
    }

    func ad(_ ad: FullScreenPresentingAd, didFailToPresentFullScreenContentWithError error: Error) {
        interstitial = nil
        let callback = onDismissed
        onDismissed = nil
        preload()
        callback?()
    }
}
