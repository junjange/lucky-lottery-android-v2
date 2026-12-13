import AVFoundation
import Foundation
import LuckyLotteryShared
import UIKit

/// Kotlin(core/ui iosMain)의 IosQrScannerBridge에 카메라 QR 스캐너를 주입한다.
enum QrScannerBridgeSetup {
    static func register() {
        IosQrScannerBridge.shared.scan = { onResult in
            // 버튼을 연달아 누르면 스캐너가 두 번 뜨려다 두 번째 present가 무시되고 콜백이 꼬인다.
            guard let root = topViewController(), !(root is QrScannerViewController) else {
                onResult(nil)
                return
            }
            let scanner = QrScannerViewController()
            scanner.modalPresentationStyle = .fullScreen
            // 스캐너를 약하게 잡는다. 강하게 잡으면 스캐너 → 클로저 → 스캐너로 서로 잡아 화면이 해제되지 않았다.
            scanner.onResult = { [weak scanner] value in
                guard let scanner else {
                    onResult(value)
                    return
                }
                scanner.dismiss(animated: true) {
                    onResult(value)
                }
            }
            root.present(scanner, animated: true)
        }
    }

    /// 메인 창의 맨 위 화면. key window를 쓰지 않는 이유는 AdBridgeSetup.rootViewController 참고.
    private static func topViewController() -> UIViewController? {
        AdBridgeSetup.rootViewController()
    }
}

final class QrScannerViewController: UIViewController, AVCaptureMetadataOutputObjectsDelegate {
    var onResult: ((String?) -> Void)?

    private let session = AVCaptureSession()
    /// 세션 시작·정지를 한 줄로 세운다. 시작이 끝나기 전에 '닫기'를 눌러도 정지가 시작 뒤에 돌아
    /// 카메라가 켜진 채 남지 않는다. 둘 다 오래 걸리는 호출이라 메인 스레드에서 하지 않는다.
    private let sessionQueue = DispatchQueue(label: "luckylottery.qr.session")
    private var didFinish = false
    private var didRequestAccess = false

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .black
        setupCloseButton()
    }

    /// 권한 요청은 화면이 붙은 뒤에 한다. 이미 거부된 상태면 콜백이 바로 오는데,
    /// viewDidLoad 시점에는 아직 화면 계층에 없어 알림 창을 띄우지 못한다.
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        guard !didRequestAccess else { return }
        didRequestAccess = true
        AVCaptureDevice.requestAccess(for: .video) { [weak self] granted in
            DispatchQueue.main.async {
                guard let self else { return }
                if granted {
                    self.startSession()
                } else {
                    // 방금 시스템 창에서 거부했으면 그 선택을 존중해 조용히 닫는다. 다음에 QR 확인을 누르면
                    // 이미 거부된 상태라 Kotlin(QrScanLauncher.ios.kt)이 스캐너 대신 설정 안내 창을 띄운다.
                    self.finish(with: nil)
                }
            }
        }
    }

    private func startSession() {
        guard
            let device = AVCaptureDevice.default(for: .video),
            let input = try? AVCaptureDeviceInput(device: device),
            session.canAddInput(input)
        else {
            showUnavailableMessage()
            return
        }
        session.addInput(input)

        let output = AVCaptureMetadataOutput()
        guard session.canAddOutput(output) else {
            finish(with: nil)
            return
        }
        session.addOutput(output)
        output.setMetadataObjectsDelegate(self, queue: .main)
        output.metadataObjectTypes = [.qr]

        let preview = AVCaptureVideoPreviewLayer(session: session)
        preview.frame = view.bounds
        preview.videoGravity = .resizeAspectFill
        view.layer.insertSublayer(preview, at: 0)

        sessionQueue.async { [session] in
            session.startRunning()
        }
    }

    private func setupCloseButton() {
        let button = UIButton(type: .system)
        button.setTitle("닫기", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = .systemFont(ofSize: 17, weight: .semibold)
        button.translatesAutoresizingMaskIntoConstraints = false
        button.addTarget(self, action: #selector(closeTapped), for: .touchUpInside)
        view.addSubview(button)
        NSLayoutConstraint.activate([
            button.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 16),
            button.trailingAnchor.constraint(equalTo: view.safeAreaLayoutGuide.trailingAnchor, constant: -20),
        ])
    }

    @objc private func closeTapped() {
        finish(with: nil)
    }

    /// 시뮬레이터 등 카메라가 없는 환경 안내
    private func showUnavailableMessage() {
        let label = UILabel()
        label.text = "카메라를 사용할 수 없는 기기예요"
        label.textColor = .white
        label.font = .systemFont(ofSize: 16, weight: .medium)
        label.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(label)
        NSLayoutConstraint.activate([
            label.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            label.centerYAnchor.constraint(equalTo: view.centerYAnchor),
        ])
    }

    func metadataOutput(
        _ output: AVCaptureMetadataOutput,
        didOutput metadataObjects: [AVMetadataObject],
        from connection: AVCaptureConnection
    ) {
        guard
            let object = metadataObjects.first as? AVMetadataMachineReadableCodeObject,
            let value = object.stringValue
        else { return }
        finish(with: value)
    }

    private func finish(with value: String?) {
        guard !didFinish else { return }
        didFinish = true
        sessionQueue.async { [session] in
            if session.isRunning {
                session.stopRunning()
            }
        }
        onResult?(value)
    }
}
