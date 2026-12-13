import CropViewController
import Foundation
import LuckyLotteryShared
import PhotosUI
import UIKit

/// Kotlin(core/ui iosMain)의 IosImagePickerBridge에 "사진 고르기 → 번호 부분 자르기"를 주입한다.
/// 자른 이미지를 임시 파일(JPEG)로 저장해 경로를 돌려준다 (Vision OCR 입력용).
///
/// Android(canhub cropper)와 같은 흐름이다. 자르지 않은 복권 사진에는 회차, 날짜, 바코드,
/// "자동" 같은 글자가 함께 찍혀 있어 번호 줄을 고르기 어렵다.
enum PhotoPickerBridgeSetup {
    /// 진행 중인 흐름. 있으면 새 요청을 무시한다.
    /// 버튼을 연달아 누르면 두 번째 요청이 첫 번째의 delegate를 덮어써(피커의 delegate는 weak)
    /// 첫 피커에서 고르든 닫든 아무 일도 일어나지 않았다.
    private static var activeFlow: PickAndCropFlow?

    static func register() {
        IosImagePickerBridge.shared.pickImage = { onResult in
            // 앞선 흐름의 화면이 창에서 떨어져 나갔으면(응답이 다시 올 수 없음) 막힌 것으로 보고 푼다.
            // 그대로 두면 앱을 다시 켤 때까지 사진 불러오기가 계속 무시된다.
            if let flow = activeFlow, flow.isDetached {
                activeFlow = nil
            }
            guard activeFlow == nil, let root = AdBridgeSetup.rootViewController() else {
                return
            }
            let flow = PickAndCropFlow { path in
                activeFlow = nil
                onResult(path)
            }
            activeFlow = flow
            flow.start(from: root)
        }
    }
}

private final class PickAndCropFlow: NSObject, PHPickerViewControllerDelegate, CropViewControllerDelegate {
    private let onResult: (String?) -> Void
    private var didFinish = false
    /// 지금 떠 있는 피커 또는 자르기 화면.
    private weak var current: UIViewController?

    /// 띄운 화면이 사라졌는데 결과가 오지 않은 상태.
    var isDetached: Bool {
        guard let current else { return true }
        return current.view.window == nil && current.presentingViewController == nil
    }

    init(onResult: @escaping (String?) -> Void) {
        self.onResult = onResult
    }

    func start(from root: UIViewController) {
        var configuration = PHPickerConfiguration()
        configuration.filter = .images
        configuration.selectionLimit = 1

        let picker = PHPickerViewController(configuration: configuration)
        picker.delegate = self
        current = picker
        root.present(picker, animated: true)
    }

    // MARK: 사진 고르기

    /// 닫기(취소)에도 불린다. 그때 results는 비어 있다.
    func picker(_ picker: PHPickerViewController, didFinishPicking results: [PHPickerResult]) {
        guard let provider = results.first?.itemProvider,
              provider.canLoadObject(ofClass: UIImage.self)
        else {
            picker.dismiss(animated: true) { [weak self] in self?.finish(nil) }
            return
        }

        provider.loadObject(ofClass: UIImage.self) { [weak self] object, _ in
            DispatchQueue.main.async {
                guard let self else { return }
                guard let image = object as? UIImage else {
                    picker.dismiss(animated: true) { self.finish(nil) }
                    return
                }
                // 피커를 닫은 뒤, 같은 자리에서 자르기 화면을 띄운다.
                let presenter = picker.presentingViewController
                picker.dismiss(animated: true) {
                    guard let presenter else {
                        self.finish(nil)
                        return
                    }
                    self.presentCrop(image: image, from: presenter)
                }
            }
        }
    }

    // MARK: 자르기

    private func presentCrop(image: UIImage, from presenter: UIViewController) {
        let crop = CropViewController(croppingStyle: .default, image: image)
        crop.delegate = self
        crop.title = "번호 부분만 남겨 주세요"
        crop.doneButtonTitle = "완료"
        crop.cancelButtonTitle = "취소"
        // 번호 줄은 가로로 길어서 비율을 고정하지 않는다. 돌리기와 뒤집기는 쓸 일이 없다.
        crop.aspectRatioPickerButtonHidden = true
        crop.rotateButtonsHidden = true
        crop.resetButtonHidden = false
        crop.modalPresentationStyle = .fullScreen
        current = crop
        presenter.present(crop, animated: true)
    }

    func cropViewController(
        _ cropViewController: CropViewController,
        didCropToImage image: UIImage,
        withRect cropRect: CGRect,
        angle: Int
    ) {
        let path = Self.writeUpright(image)
        cropViewController.dismiss(animated: true) { [weak self] in self?.finish(path) }
    }

    func cropViewController(_ cropViewController: CropViewController, didFinishCancelled cancelled: Bool) {
        cropViewController.dismiss(animated: true) { [weak self] in self?.finish(nil) }
    }

    private func finish(_ path: String?) {
        guard !didFinish else { return }
        didFinish = true
        onResult(path)
    }

    /// 방향 정보를 픽셀에 반영해(.up) 저장한다. Kotlin 쪽은 `UIImage.CGImage`를 Vision에 넘기는데,
    /// CGImage에는 방향이 없어서 세로로 찍은 사진이 옆으로 누운 채 인식된다.
    private static func writeUpright(_ image: UIImage) -> String? {
        let format = UIGraphicsImageRendererFormat.default()
        format.scale = image.scale
        let upright = UIGraphicsImageRenderer(size: image.size, format: format).image { _ in
            image.draw(in: CGRect(origin: .zero, size: image.size))
        }
        guard let data = upright.jpegData(compressionQuality: 0.9) else { return nil }
        let path = NSTemporaryDirectory() + "lottery_ocr_\(UUID().uuidString).jpg"
        do {
            try data.write(to: URL(fileURLWithPath: path))
            return path
        } catch {
            return nil
        }
    }
}
