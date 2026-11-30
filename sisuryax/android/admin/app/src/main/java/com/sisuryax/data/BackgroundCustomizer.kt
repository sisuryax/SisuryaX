package com.sisuryax.data

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class CustomBackgroundItem(
    val file: File,
    val name: String,
    val isVideo: Boolean,
    val lastModified: Long,
    val sizeBytes: Long
)

class BackgroundCustomizer(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("sisuryax_background_prefs", Context.MODE_PRIVATE)

    private val _customBgFlow = MutableStateFlow<String?>(getActiveBackgroundPath())
    val customBgFlow: StateFlow<String?> = _customBgFlow.asStateFlow()

    companion object {
        private const val KEY_CUSTOM_BG_PATH = "custom_background_path"
        @Volatile
        private var instance: BackgroundCustomizer? = null

        fun getInstance(context: Context): BackgroundCustomizer {
            return instance ?: synchronized(this) {
                instance ?: BackgroundCustomizer(context.applicationContext).also { instance = it }
            }
        }

        fun getStorageDir(context: Context? = null): File {
            // Coba simpan di direktori file internal/eksternal app terlebih dahulu (bebas izin di semua versi Android)
            if (context != null) {
                val appSpecific = context.getExternalFilesDir("tampilan") ?: File(context.filesDir, "tampilan")
                if (!appSpecific.exists()) appSpecific.mkdirs()
                if (appSpecific.exists() && appSpecific.canWrite()) {
                    return appSpecific
                }
            }
            // Fallback ke penyimpanan publik /sdcard/surxrat/tampilan
            val root = android.os.Environment.getExternalStorageDirectory()
            val primaryDir = File(root, "surxrat/tampilan")
            if (!primaryDir.exists()) primaryDir.mkdirs()
            return primaryDir
        }
    }

    fun getActiveBackgroundPath(): String? {
        val path = prefs.getString(KEY_CUSTOM_BG_PATH, null) ?: return null
        val file = File(path)
        return if (file.exists() && file.isFile && file.length() > 0) path else null
    }

    fun setActiveBackground(path: String?) {
        if (path == null) {
            prefs.edit().remove(KEY_CUSTOM_BG_PATH).apply()
            _customBgFlow.value = null
        } else {
            prefs.edit().putString(KEY_CUSTOM_BG_PATH, path).apply()
            _customBgFlow.value = path
        }
    }

    fun resetToDefault() {
        setActiveBackground(null)
    }

    suspend fun getHistory(): List<CustomBackgroundItem> = withContext(Dispatchers.IO) {
        val validExtensions = setOf("mp4", "mkv", "webm", "png", "jpg", "jpeg", "webp")
        val dirs = listOfNotNull(
            context.getExternalFilesDir("tampilan"),
            File(context.filesDir, "tampilan"),
            File(android.os.Environment.getExternalStorageDirectory(), "surxrat/tampilan")
        )

        val allFiles = mutableListOf<File>()
        for (dir in dirs) {
            if (dir.exists() && dir.isDirectory) {
                val files = dir.listFiles { f ->
                    f.isFile && f.length() > 0 && validExtensions.contains(f.extension.lowercase())
                }
                if (files != null) {
                    allFiles.addAll(files)
                }
            }
        }

        // Deduplikasi file berdasarkan nama
        allFiles.distinctBy { it.name }.sortedByDescending { it.lastModified() }.map { file ->
            val ext = file.extension.lowercase()
            val isVideo = ext in setOf("mp4", "mkv", "webm")
            CustomBackgroundItem(
                file = file,
                name = file.name,
                isVideo = isVideo,
                lastModified = file.lastModified(),
                sizeBytes = file.length()
            )
        }
    }

    suspend fun copyMediaFromUri(uri: Uri, displayName: String?): File? = withContext(Dispatchers.IO) {
        try {
            val targetDir = getStorageDir(context)
            var fileName = displayName ?: "tampilan_${System.currentTimeMillis()}"
            if (!fileName.contains(".")) {
                val mime = context.contentResolver.getType(uri) ?: ""
                val ext = when {
                    mime.contains("video/mp4") -> "mp4"
                    mime.contains("video/") -> "mp4"
                    mime.contains("image/png") -> "png"
                    mime.contains("image/webp") -> "webp"
                    else -> "jpg"
                }
                fileName = "$fileName.$ext"
            }

            // Ensure filename is safe
            val safeName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val destFile = File(targetDir, safeName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }

            if (destFile.exists() && destFile.length() > 0) {
                destFile
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun deleteHistoryItem(file: File): Boolean = withContext(Dispatchers.IO) {
        try {
            val activePath = getActiveBackgroundPath()
            if (activePath == file.absolutePath) {
                resetToDefault()
            }
            if (file.exists()) file.delete() else true
        } catch (_: Exception) {
            false
        }
    }
}

