package com.lexnicholls.stitchlog.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LinkPreview(
    val url: String?,
    val title: String?,
    val imageUrl: String?
)

object LinkMetadataFetcher {

    private val urlRegex = Regex("""https?://[^\s]+""")
    private val youtubeVideoIdRegex = Regex("""(?:youtube\.com/(?:watch\?v=|shorts/)|youtu\.be/)([\w-]+)""")

    suspend fun fetchLinkPreview(rawText: String): LinkPreview = withContext(Dispatchers.IO) {
        val extractedUrl = urlRegex.find(rawText)?.value ?: return@withContext LinkPreview(null, null, null)

        // 1. Check if YouTube
        val ytMatch = youtubeVideoIdRegex.find(extractedUrl)
        if (ytMatch != null) {
            val videoId = ytMatch.groupValues[1]
            val thumbnailUrl = "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
            var title: String? = null

            try {
                val encodedUrl = URLEncoder.encode(extractedUrl, "UTF-8")
                val oembedUrl = "https://www.youtube.com/oembed?url=$encodedUrl&format=json"
                val conn = (URL(oembedUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5000
                    readTimeout = 5000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile)")
                }
                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    val response = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(response)
                    title = json.optString("title").takeIf { it.isNotBlank() }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            return@withContext LinkPreview(
                url = extractedUrl,
                title = title,
                imageUrl = thumbnailUrl
            )
        }

        // 2. OpenGraph Meta Tags Extraction for Instagram, Pinterest or other Websites
        try {
            val conn = (URL(extractedUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile)")
                instanceFollowRedirects = true
            }

            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                val html = conn.inputStream.bufferedReader().use { it.readText() }

                var title = extractMetaContent(html, "og:title")
                if (title == null) {
                    val titleRegex = Regex("""<title[^>]*>(.*?)</title>""", RegexOption.IGNORE_CASE)
                    title = titleRegex.find(html)?.groupValues?.get(1)?.trim()
                }

                val imageUrl = extractMetaContent(html, "og:image")

                return@withContext LinkPreview(
                    url = extractedUrl,
                    title = title,
                    imageUrl = imageUrl
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext LinkPreview(url = extractedUrl, title = null, imageUrl = null)
    }

    private fun extractMetaContent(html: String, propertyName: String): String? {
        val regex1 = Regex("""<meta\s+property=["']$propertyName["']\s+content=["'](.*?)["']""", RegexOption.IGNORE_CASE)
        val match1 = regex1.find(html)
        if (match1 != null) return match1.groupValues[1].trim().takeIf { it.isNotBlank() }

        val regex2 = Regex("""<meta\s+content=["'](.*?)["']\s+property=["']$propertyName["']""", RegexOption.IGNORE_CASE)
        val match2 = regex2.find(html)
        if (match2 != null) return match2.groupValues[1].trim().takeIf { it.isNotBlank() }

        return null
    }
}
