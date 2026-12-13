package junjange.core.ocr.service

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.UIKit.UIImage
import platform.Vision.VNImageRequestHandler
import platform.Vision.VNRecognizeTextRequest
import platform.Vision.VNRecognizedText
import platform.Vision.VNRecognizedTextObservation
import platform.Vision.VNRequestTextRecognitionLevelAccurate

/**
 * Apple Vision text recognition. One recognized line per output line.
 *
 * The image must already be upright: the Swift picker bridge redraws the cropped image with
 * orientation `.up` before writing it, because `UIImage.CGImage` drops the EXIF orientation and
 * Vision would otherwise read a portrait photo sideways.
 *
 * `performRequests` is synchronous, so it runs on [Dispatchers.Default] (iOS has no `Dispatchers.IO`).
 */
@OptIn(ExperimentalForeignApi::class)
internal class IosOcrService : OcrService {
    override suspend fun getTextOfImage(imagePath: String): String =
        withContext(Dispatchers.Default) {
            val cgImage = UIImage(contentsOfFile = imagePath)?.CGImage ?: return@withContext ""

            val lines = mutableListOf<String>()
            val request =
                VNRecognizeTextRequest { request, _ ->
                    request?.results.orEmpty().forEach { observation ->
                        val text =
                            (observation as? VNRecognizedTextObservation)
                                ?.topCandidates(1u)
                                ?.firstOrNull()
                                ?.let { (it as? VNRecognizedText)?.string }
                        if (!text.isNullOrBlank()) lines += text
                    }
                }.apply {
                    recognitionLevel = VNRequestTextRecognitionLevelAccurate
                    recognitionLanguages = listOf("ko-KR", "en-US")
                    usesLanguageCorrection = false
                }

            val handler = VNImageRequestHandler(cGImage = cgImage, options = emptyMap<Any?, Any?>())
            handler.performRequests(listOf(request), null)

            lines.joinToString("\n")
        }
}
