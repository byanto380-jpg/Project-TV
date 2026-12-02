package com.example.util

import java.net.URI

enum class StreamKind {
    HLS_OR_MEDIA,
    YOUTUBE_EMBED,
    WEB_PORTAL
}

object UrlValidator {

    fun isValidHttpUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
            (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun classifyStream(rawUrl: String): StreamKind {
        val trimmed = rawUrl.trim().lowercase()
        return when {
            trimmed.contains("youtube.com") || trimmed.contains("youtu.be") -> StreamKind.YOUTUBE_EMBED
            trimmed.contains(".m3u8") ||
                trimmed.contains(".mpd") ||
                trimmed.contains(".mp4") ||
                trimmed.contains(".ts") ||
                trimmed.contains("/hls/") -> StreamKind.HLS_OR_MEDIA
            else -> StreamKind.WEB_PORTAL
        }
    }

    fun normalizeYouTubeEmbedUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        return try {
            val uri = URI(trimmed)
            val host = uri.host?.lowercase().orEmpty()
            val path = uri.path.orEmpty()
            val query = uri.rawQuery.orEmpty()

            if (path.startsWith("/embed/")) {
                return if (query.contains("autoplay=")) trimmed
                else if (query.isEmpty()) "$trimmed?autoplay=1" else "$trimmed&autoplay=1"
            }

            if (host.contains("youtu.be")) {
                val videoId = path.trimStart('/').substringBefore('/')
                if (videoId.isNotEmpty()) {
                    return "https://www.youtube.com/embed/$videoId?autoplay=1"
                }
            }

            if (path.startsWith("/live/")) {
                val videoId = path.removePrefix("/live/").substringBefore('/')
                if (videoId.isNotEmpty()) {
                    return "https://www.youtube.com/embed/$videoId?autoplay=1"
                }
            }

            val vParam = query.split('&')
                .firstOrNull { it.startsWith("v=") }
                ?.substringAfter("v=")
                ?.substringBefore('&')
            if (!vParam.isNullOrBlank()) {
                return "https://www.youtube.com/embed/$vParam?autoplay=1"
            }

            trimmed
        } catch (_: Exception) {
            trimmed
        }
    }

    fun normalizeExternalPlayUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        return try {
            val uri = URI(trimmed)
            val host = uri.host?.lowercase().orEmpty()
            val path = uri.path.orEmpty()
            val query = uri.rawQuery.orEmpty()
            if (host.contains("youtube.com") && path.startsWith("/embed/")) {
                val channelParam = query.split('&')
                    .firstOrNull { it.startsWith("channel=") }
                    ?.substringAfter("channel=")
                    ?.substringBefore('&')
                if (!channelParam.isNullOrBlank()) {
                    return "https://www.youtube.com/channel/$channelParam/live"
                }
                val videoId = path.removePrefix("/embed/").substringBefore('/')
                if (videoId.isNotEmpty() && videoId != "live_stream") {
                    return "https://www.youtube.com/watch?v=$videoId"
                }
            }
            trimmed
        } catch (_: Exception) {
            trimmed
        }
    }
}
