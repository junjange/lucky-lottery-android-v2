package junjange.core.ocr.service

import com.googlecode.tesseract.android.TessBaseAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Tesseract is initialized lazily on the first recognition (copying ~6 traineddata files and
 * `init` take a noticeable time) instead of when Koin first resolves the service, which used to be
 * the main thread while opening the My Number screen.
 *
 * [TessBaseAPI] is not thread-safe, so recognitions are serialized with a [Mutex].
 */
internal class AndroidOcrService(
    private val createTesseract: () -> TessBaseAPI,
) : OcrService {
    private val mutex = Mutex()
    private var tess: TessBaseAPI? = null

    override suspend fun getTextOfImage(imagePath: String): String =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val api = tess ?: createTesseract().also { tess = it }
                api.setImage(File(imagePath))
                api.utF8Text.orEmpty()
            }
        }
}
