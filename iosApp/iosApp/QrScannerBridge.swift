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
            scanner.onResult = { value in
                scanner.dismiss(animated: true) {
                    onResult(value)
                }
            }
            root.present(scanner, animated: true)
        }
    }

    private static func topViewController() -> UIViewController? {
        var top = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap { $0.windows }
            .first { $0.isKeyWindow }?
            .rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }
}

final class QrScannerViewController: UIViewController, AVCaptureMetadataOutputObjectsDelegate {
    var onResult: ((String?) -> Void)?

    private let session = AVCaptureSession()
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
                    // 예전에는 말없이 닫혀서, 다시 눌러도 아무 반응이 없는 버튼처럼 보였다.
                    // 한 번 거부하면 시스템은 다시 묻지 않으므로 설정으로 보내는 길을 알려 준다.
                    self.showPermissionDeniedAlert()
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

        DispatchQueue.global(qos: .userInitiated).async { [session] in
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

    private func showPermissionDeniedAlert() {
        let alert = UIAlertController(
            title: "카메라 권한이 필요해요",
            message: "복권 QR 코드를 읽으려면 설정에서 카메라 접근을 허용해 주세요.",
            preferredStyle: .alert
        )
        alert.addAction(UIAlertAction(title: "닫기", style: .cancel) { [weak self] _ in
            self?.finish(with: nil)
        })
        alert.addAction(UIAlertAction(title: "설정 열기", style: .default) { [weak self] _ in
            if let url = URL(string: UIApplication.openSettingsURLString) {
                UIApplication.shared.open(url)
            }
            self?.finish(with: nil)
        })
        present(alert, animated: true)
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
        if session.isRunning {
            session.stopRunning()
        }
        onResult?(value)
    }
}
