package com.example.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Safely copies user-selected PDFs and cover images (from zero-permission
 * PickVisualMedia / OpenDocument contracts) into internal app storage.
 */
class LocalFileStorage(private val context: Context) {
    private val pdfDir: File
        get() = File(context.filesDir, "pdfs").apply { if (!exists()) mkdirs() }

    private val coverDir: File
        get() = File(context.filesDir, "covers").apply { if (!exists()) mkdirs() }

    suspend fun copyPdfFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dest = File(pdfDir, "book_${UUID.randomUUID()}.pdf")
            val input = context.contentResolver.openInputStream(uri)
                ?: error("Tanlangan PDF faylni o‘qib bo‘lmadi")
            input.use { src ->
                dest.outputStream().use { dst ->
                    src.copyTo(dst)
                }
            }
            if (!dest.exists() || dest.length() == 0L) {
                dest.delete()
                error("PDF fayl bo‘sh")
            }
            dest.absolutePath
        }
    }

    suspend fun copyCoverFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dest = File(coverDir, "cover_${UUID.randomUUID()}.jpg")
            val input = context.contentResolver.openInputStream(uri)
                ?: error("Tanlangan rasmni o‘qib bo‘lmadi")
            input.use { src ->
                dest.outputStream().use { dst ->
                    src.copyTo(dst)
                }
            }
            if (!dest.exists() || dest.length() == 0L) {
                dest.delete()
                error("Rasm fayli bo‘sh")
            }
            dest.absolutePath
        }
    }

    fun deleteIfLocal(path: String?) {
        if (path != null && path.startsWith(context.filesDir.absolutePath)) {
            runCatching { File(path).delete() }
        }
    }
}
