package com.example.booking.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

object FileUtils {
    private const val MAX_FILE_SIZE_BYTES = 2 * 1024 * 1024L // 2 MB (REQ-53, NFR-14)
    private val ALLOWED_TYPES = setOf("image/jpeg", "image/png", "image/jpg")

    data class ValidatedImage(
        val file: File,
        val mimeType: String,
        val fileName: String
    )

    fun String.toPlainPart(): RequestBody =
        this.toRequestBody("text/plain".toMediaTypeOrNull())

    /**
     * Validasi format JPG/PNG dan ukuran maksimal 2 MB di sisi klien sebelum unggah (REQ-53).
     * Mengembalikan Pair(ValidatedImage?, errorMessage?).
     */
    fun validateAndCopyToCache(context: Context, uri: Uri, prefix: String = "img"): Pair<ValidatedImage?, String?> {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri)?.lowercase()

        var displayName = "${prefix}_${System.currentTimeMillis()}.jpg"
        var size = -1L
        resolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) cursor.getString(nameIndex)?.let { displayName = it }
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
            }
        }

        val extOk = displayName.lowercase().endsWith(".jpg") ||
            displayName.lowercase().endsWith(".jpeg") ||
            displayName.lowercase().endsWith(".png")

        val resolvedMime = when {
            mimeType in ALLOWED_TYPES -> if (mimeType == "image/png") "image/png" else "image/jpeg"
            extOk && displayName.lowercase().endsWith(".png") -> "image/png"
            extOk -> "image/jpeg"
            else -> return null to "Format file harus JPG atau PNG"
        }

        if (size > MAX_FILE_SIZE_BYTES) {
            return null to "Ukuran file maksimal 2 MB"
        }

        val ext = if (resolvedMime == "image/png") ".png" else ".jpg"
        val cacheFile = File(context.cacheDir, "${prefix}_${System.currentTimeMillis()}$ext")

        return try {
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(cacheFile).use { output ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        total += read
                        if (total > MAX_FILE_SIZE_BYTES) {
                            output.close()
                            cacheFile.delete()
                            return null to "Ukuran file maksimal 2 MB"
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return null to "Gagal membaca file dari galeri"

            ValidatedImage(cacheFile, resolvedMime, cacheFile.name) to null
        } catch (_: Exception) {
            cacheFile.delete()
            null to "Gagal memproses file gambar"
        }
    }

    fun ValidatedImage.toMultipartPart(partName: String): MultipartBody.Part {
        val body = file.asRequestBody(mimeType.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, fileName, body)
    }

    /**
     * Menyimpan salinan bukti pembayaran ke penyimpanan internal aplikasi (REQ-55).
     * Nama file disesuaikan dengan path server agar mudah dicocokkan saat dibaca kembali (REQ-56).
     */
    fun saveBuktiCopyLocally(context: Context, sourceFile: File, serverBuktiPath: String): File? {
        return try {
            val dir = File(context.filesDir, "bukti_bayar")
            if (!dir.exists()) dir.mkdirs()
            val fileName = serverBuktiPath.substringAfterLast('/')
            val destFile = File(dir, fileName)
            sourceFile.copyTo(destFile, overwrite = true)
            destFile
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Mengambil file salinan lokal bukti bayar jika tersedia (REQ-56).
     */
    fun getLocalBuktiFile(context: Context, serverBuktiPath: String?): File? {
        if (serverBuktiPath.isNullOrBlank()) return null
        val fileName = serverBuktiPath.substringAfterLast('/')
        val file = File(File(context.filesDir, "bukti_bayar"), fileName)
        return if (file.exists() && file.length() > 0L) file else null
    }
}
