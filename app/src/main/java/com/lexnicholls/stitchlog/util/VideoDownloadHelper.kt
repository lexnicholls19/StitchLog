package com.lexnicholls.stitchlog.util

import android.content.Context
import android.net.Uri
import android.util.Log
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object VideoDownloadHelper {

    private const val VIDEOS_DIR = "utility_videos"
    private const val PREFS_NAME = "youtubedl_prefs"
    private const val KEY_LAST_UPDATE = "last_update_timestamp"

    @Volatile
    private var isInitialized = false

    @Synchronized
    fun ensureInitialized(context: Context) {
        if (!isInitialized) {
            try {
                YoutubeDL.getInstance().init(context.applicationContext)
                isInitialized = true
            } catch (e: YoutubeDLException) {
                Log.e("VideoDownloadHelper", "Error initializing YoutubeDL", e)
            } catch (e: Exception) {
                Log.e("VideoDownloadHelper", "Unexpected error initializing YoutubeDL", e)
            }
        }
    }

    fun cleanInstagramUrl(url: String): String {
        val trimmed = url.trim()
        val base = if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            "https://$trimmed"
        } else {
            trimmed
        }
        return base.split("?").firstOrNull()?.trim() ?: base
    }

    suspend fun updateYtDlpIfNeeded(context: Context, force: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        ensureInitialized(context)

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastUpdate = prefs.getLong(KEY_LAST_UPDATE, 0L)
        val currentTime = System.currentTimeMillis()
        val dayInMs = 24 * 60 * 60 * 1000L

        if (force || (currentTime - lastUpdate) > dayInMs) {
            return@withContext try {
                val status = try {
                    YoutubeDL.getInstance().updateYoutubeDL(context.applicationContext, YoutubeDL.UpdateChannel.STABLE)
                } catch (_: NoSuchMethodError) {
                    YoutubeDL.getInstance().updateYoutubeDL(context.applicationContext)
                } catch (_: NoSuchFieldError) {
                    YoutubeDL.getInstance().updateYoutubeDL(context.applicationContext)
                }

                Log.i("VideoDownloadHelper", "yt-dlp update status: $status")
                prefs.edit().putLong(KEY_LAST_UPDATE, currentTime).apply()
                true
            } catch (e: Exception) {
                Log.e("VideoDownloadHelper", "Error updating yt-dlp binary: ${e.message}", e)
                false
            }
        }
        return@withContext true
    }

    suspend fun isDownloadableVideo(context: Context, url: String): Boolean = withContext(Dispatchers.IO) {
        ensureInitialized(context)

        val cleanUrl = cleanInstagramUrl(url)
        val urlLower = cleanUrl.lowercase()

        // 1. YouTube URLs are always downloadable videos
        if (urlLower.contains("youtube.com") || urlLower.contains("youtu.be")) {
            return@withContext true
        }

        // 2. Instagram Reels (/reel/ or /reels/) are guaranteed video links
        if (urlLower.contains("/reel/") || urlLower.contains("/reels/")) {
            return@withContext true
        }

        // 3. Instagram Generic Posts (/p/)
        if (urlLower.contains("instagram.com") || urlLower.contains("instagr.am")) {
            return@withContext try {
                val info = YoutubeDL.getInstance().getInfo(cleanUrl)
                val hasVideo = info != null && (
                    info.duration > 0 ||
                    info.ext?.equals("mp4", ignoreCase = true) == true ||
                    info.formats?.any { it.vcodec != null && it.vcodec != "none" } == true
                )
                Log.d("VideoDownloadHelper", "Instagram post check for $cleanUrl -> hasVideo=$hasVideo")
                hasVideo
            } catch (e: Exception) {
                val errorMsg = e.message ?: ""
                Log.e("VideoDownloadHelper", "Instagram post getInfo error:\n$errorMsg", e)
                if (errorMsg.contains("no video", ignoreCase = true) || errorMsg.contains("There is no video", ignoreCase = true)) {
                    false
                } else {
                    // For rate limits, login prompts or other errors, allow trying download
                    true
                }
            }
        }

        return@withContext false
    }

    suspend fun downloadVideo(
        context: Context,
        url: String,
        onProgress: (Float, String) -> Unit = { _, _ -> }
    ): Pair<String?, String?> = withContext(Dispatchers.IO) {
        ensureInitialized(context)
        updateYtDlpIfNeeded(context)

        var result = performDownload(context, url, onProgress)
        if (result.first == null) {
            Log.i("VideoDownloadHelper", "Download failed, attempting yt-dlp update and retry...")
            val updated = updateYtDlpIfNeeded(context, force = true)
            if (updated) {
                result = performDownload(context, url, onProgress)
            }
        }
        return@withContext result
    }

    private fun performDownload(
        context: Context,
        url: String,
        onProgress: (Float, String) -> Unit
    ): Pair<String?, String?> {
        val cleanUrl = cleanInstagramUrl(url)

        var destFile: File? = null
        return try {
            val dir = File(context.filesDir, VIDEOS_DIR)
            if (!dir.exists()) {
                dir.mkdirs()
            }

            val videoFileName = "video_${UUID.randomUUID()}.mp4"
            destFile = File(dir, videoFileName)

            val request = YoutubeDLRequest(cleanUrl).apply {
                addOption("-o", destFile.absolutePath)
                addOption("-f", "best[ext=mp4][height<=720]/best[ext=mp4]/best")
                addOption("--no-update")
            }

            YoutubeDL.getInstance().execute(request) { progress, _, line ->
                onProgress(progress, line ?: "")
            }

            val file = destFile
            if (file.exists() && file.length() > 0) {
                val thumbPath = MediaStorageHelper.generateVideoThumbnail(context, file.absolutePath)
                Pair(file.absolutePath, thumbPath)
            } else {
                if (destFile.exists()) {
                    destFile.delete()
                }
                Pair(null, "Archivo de video no generado")
            }
        } catch (e: Exception) {
            val fullError = e.message ?: "Error al descargar el video"
            Log.e("VideoDownloadHelper", "Full error:\n$fullError", e)
            if (destFile?.exists() == true) {
                try {
                    destFile.delete()
                } catch (_: Exception) { }
            }
            Pair(null, fullError)
        }
    }

    fun copyLocalVideoToInternalStorage(context: Context, sourceUri: Uri): Pair<String?, String?> {
        return try {
            val dir = File(context.filesDir, VIDEOS_DIR)
            if (!dir.exists()) {
                dir.mkdirs()
            }

            val videoFileName = "video_${UUID.randomUUID()}.mp4"
            val destFile = File(dir, videoFileName)

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }

            if (destFile.exists() && destFile.length() > 0) {
                val thumbPath = MediaStorageHelper.generateVideoThumbnail(context, destFile.absolutePath)
                Pair(destFile.absolutePath, thumbPath)
            } else {
                if (destFile.exists()) {
                    destFile.delete()
                }
                Pair(null, null)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Pair(null, null)
        }
    }
}
