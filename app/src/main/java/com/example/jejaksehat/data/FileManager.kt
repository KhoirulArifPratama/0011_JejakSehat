package com.example.jejaksehat.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ImportedFile(val name: String, val mime: String, val sizeKb: Int)
data class StorageInfo(val fileCount: Int, val totalKb: Long)

/**
 * Berkas dokumen medis disimpan di penyimpanan internal aplikasi.
 * Server hanya menyimpan metadata (nama berkas, mime, ukuran).
 */
class FileManager(private val context: Context) {
    private val dir: File get() = File(context.filesDir, "dokumen").apply { mkdirs() }
    private val maxBytes = 5L * 1024L * 1024L

    fun file(name: String): File = File(dir, name)
    fun exists(name: String): Boolean = name.isNotBlank() && file(name).exists()
    fun delete(name: String) { runCatching { if (name.isNotBlank()) file(name).delete() } }

    fun storageInfo(): StorageInfo {
        val files = dir.listFiles() ?: emptyArray()
        return StorageInfo(files.count { it.isFile }, files.sumOf { it.length() } / 1024)
    }

    /** Membuat URI kamera lewat FileProvider (berkas sementara di cache). */
    fun newCameraTarget(): Pair<Uri, File> {
        val cameraDir = File(context.cacheDir, "camera").apply { mkdirs() }
        val temp = File(cameraDir, "cam_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", temp)
        return uri to temp
    }

    suspend fun importGallery(uri: Uri, kunjunganId: Int): Result<ImportedFile> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val rawMime = resolver.getType(uri)?.lowercase()?.takeIf { it.isNotBlank() }
            val hint = uri.lastPathSegment.orEmpty().lowercase()
            val mime = when {
                rawMime == "image/jpg" -> "image/jpeg"
                rawMime != null -> rawMime
                hint.endsWith(".png") -> "image/png"
                hint.endsWith(".jpg") || hint.endsWith(".jpeg") -> "image/jpeg"
                else -> ""
            }
            if (mime != "image/jpeg" && mime != "image/png") {
                error("Berkas harus berformat JPG atau PNG")
            }

            val ext = if (mime == "image/png") "png" else "jpg"
            val target = file("dok_${kunjunganId}_${System.currentTimeMillis()}.$ext")
            try {
                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(target).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var total = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            total += read
                            if (total > maxBytes) error("Ukuran berkas maksimal 5 MB")
                            output.write(buffer, 0, read)
                        }
                        if (total <= 0L) error("Berkas tidak bisa dibaca")
                    }
                } ?: error("Berkas tidak bisa dibaca")
            } catch (e: Exception) {
                target.delete()
                throw e
            }

            val actual = target.length()
            if (actual <= 0L) {
                target.delete()
                error("Berkas tidak bisa dibaca")
            }
            ImportedFile(target.name, mime, (actual / 1024L).toInt().coerceAtLeast(1))
        }
    }

    suspend fun importCamera(temp: File, kunjunganId: Int): Result<ImportedFile> = withContext(Dispatchers.IO) {
        runCatching {
            if (!temp.exists()) error("Foto tidak tersimpan")
            if (temp.length() > maxBytes) { temp.delete(); error("Ukuran foto maksimal 5 MB") }
            val name = "dok_${kunjunganId}_${System.currentTimeMillis()}.jpg"
            temp.copyTo(file(name), overwrite = true)
            temp.delete()
            ImportedFile(name, "image/jpeg", (file(name).length() / 1024L).toInt().coerceAtLeast(1))
        }
    }
}
