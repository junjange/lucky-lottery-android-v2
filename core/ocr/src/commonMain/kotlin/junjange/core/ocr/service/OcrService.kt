package junjange.core.ocr.service

/**
 * Extracts text from an image on disk.
 *
 * Android is backed by Tesseract (tesseract4android); iOS uses the Apple Vision
 * framework (`VNRecognizeTextRequest`).
 *
 * Recognition takes seconds and must not run on the main thread, so it is a suspend function and
 * each implementation moves the work to a background dispatcher itself. Callers can call it from
 * any context.
 */
interface OcrService {
    suspend fun getTextOfImage(imagePath: String): String
}
