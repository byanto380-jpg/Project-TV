package com.example.util

import com.example.data.model.FootballMatch
import com.example.data.model.PlayStoreCatalogItem
import com.example.data.model.StreamingApp
import com.example.data.model.TvChannel

enum class VoiceShortcutType(val title: String, val subtitle: String) {
    OPEN_PLAY_STORE("Google Play Store TV", "Buka katalog & pencarian aplikasi TV terbaru"),
    OPEN_SETTINGS("Setelan Smart Home TV", "Atur jam digital, lokasi adzan, wallpaper & channel"),
    OPEN_SCREEN_SAVER("Screen Saver OLED", "Tampilkan mode layar istirahat ambient"),
    OPEN_WEATHER("Prakiraan Cuaca", "Lihat detail suhu, kondisi & prakiraan cuaca"),
    CYCLE_THEME("Ganti Tema Wallpaper", "Ubah latar belakang animasi launcher")
}

data class LauncherSearchResults(
    val rawQuery: String = "",
    val normalizedQuery: String = "",
    val apps: List<StreamingApp> = emptyList(),
    val channels: List<TvChannel> = emptyList(),
    val matches: List<FootballMatch> = emptyList(),
    val playStoreItems: List<PlayStoreCatalogItem> = emptyList(),
    val shortcutActions: List<VoiceShortcutType> = emptyList()
) {
    val totalCount: Int
        get() = apps.size + channels.size + matches.size + playStoreItems.size + shortcutActions.size

    val isEmpty: Boolean
        get() = totalCount == 0
}

object LauncherSearchUtil {

    private val commandPrefixes = listOf(
        "tolong bukakan aplikasi ",
        "tolong buka aplikasi ",
        "tolong putarkan channel ",
        "tolong putar channel ",
        "tolong bukakan ",
        "tolong buka ",
        "tolong putarkan ",
        "tolong putar ",
        "tolong carikan ",
        "tolong cari ",
        "bukakan aplikasi ",
        "buka aplikasi ",
        "bukakan channel ",
        "buka channel ",
        "bukakan ",
        "buka ",
        "putarkan channel ",
        "putarkan siaran ",
        "putar channel ",
        "putar siaran ",
        "putarkan ",
        "putar ",
        "tonton channel ",
        "tonton siaran ",
        "nonton channel ",
        "nonton siaran ",
        "tonton ",
        "nonton ",
        "nyalakan ",
        "tampilkan jadwal ",
        "tampilkan ",
        "lihat jadwal ",
        "lihat ",
        "carikan aplikasi ",
        "carikan channel ",
        "cari aplikasi ",
        "cari channel ",
        "carikan ",
        "cari ",
        "cek ",
        "ganti ",
        "open ",
        "launch ",
        "play ",
        "watch ",
        "search for ",
        "search ",
        "find ",
        "show "
    ).sortedByDescending { it.length }

    fun extractSearchKeywords(rawVoiceText: String): String {
        val cleaned = rawVoiceText.trim().replace(Regex("\\s+"), " ")
        if (cleaned.isEmpty()) return ""

        val lower = cleaned.lowercase()
        if (lower == "play store" || lower.startsWith("play store ")) {
            return cleaned
        }

        for (prefix in commandPrefixes) {
            if (lower.startsWith(prefix) && cleaned.length > prefix.length) {
                return cleaned.substring(prefix.length).trim()
            }
        }
        return cleaned
    }

    fun search(
        query: String,
        apps: List<StreamingApp>,
        channels: List<TvChannel>,
        matches: List<FootballMatch>,
        playStoreCatalog: List<PlayStoreCatalogItem>
    ): LauncherSearchResults {
        val raw = query.trim()
        if (raw.isEmpty()) return LauncherSearchResults()

        val keywords = extractSearchKeywords(raw)
        val tokens = keywords
            .lowercase()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        if (tokens.isEmpty()) return LauncherSearchResults(rawQuery = raw)

        val matchedApps = apps
            .mapNotNull { app ->
                val score = scoreText(
                    query = keywords,
                    tokens = tokens,
                    primary = app.name,
                    secondary = "${app.subtitle} ${app.category.label} ${app.installedPackage.orEmpty()} ${app.packageCandidates.joinToString(" ")}"
                )
                if (score > 0) app to score else null
            }
            .sortedByDescending { it.second }
            .map { it.first }

        val matchedChannels = channels
            .mapNotNull { channel ->
                val haramainHint = if (channel.isHaramain) "mekkah madinah ka'bah nabawi arab haramain" else ""
                val score = scoreText(
                    query = keywords,
                    tokens = tokens,
                    primary = channel.name,
                    secondary = "${channel.subtitle} ${channel.categoryEnum.label} $haramainHint"
                )
                if (score > 0) channel to score else null
            }
            .sortedByDescending { it.second }
            .map { it.first }

        val matchedMatches = matches
            .mapNotNull { match ->
                val liveHint = if (match.isLive) "live langsung bola sepak bola" else "jadwal bola sepak bola"
                val score = scoreText(
                    query = keywords,
                    tokens = tokens,
                    primary = match.teams,
                    secondary = "${match.channelName} ${match.scheduleTime} $liveHint"
                )
                if (score > 0) match to score else null
            }
            .sortedByDescending { it.second }
            .map { it.first }

        val matchedStoreItems = playStoreCatalog
            .mapNotNull { item ->
                val score = scoreText(
                    query = keywords,
                    tokens = tokens,
                    primary = item.name,
                    secondary = "${item.description} ${item.developer} ${item.category.label}"
                )
                if (score > 0) item to score else null
            }
            .sortedByDescending { it.second }
            .map { it.first }

        val shortcuts = matchShortcuts(keywords.lowercase())

        return LauncherSearchResults(
            rawQuery = raw,
            normalizedQuery = keywords,
            apps = matchedApps,
            channels = matchedChannels,
            matches = matchedMatches,
            playStoreItems = matchedStoreItems,
            shortcutActions = shortcuts
        )
    }

    private fun matchShortcuts(normalizedLower: String): List<VoiceShortcutType> {
        val shortcuts = mutableListOf<VoiceShortcutType>()
        if (normalizedLower.contains("play store") || normalizedLower.contains("playstore") || normalizedLower.contains("toko aplikasi")) {
            shortcuts.add(VoiceShortcutType.OPEN_PLAY_STORE)
        }
        if (normalizedLower.contains("setelan") || normalizedLower.contains("pengaturan") || normalizedLower.contains("setting")) {
            shortcuts.add(VoiceShortcutType.OPEN_SETTINGS)
        }
        if (normalizedLower.contains("screen saver") || normalizedLower.contains("screensaver") || normalizedLower.contains("layar istirahat")) {
            shortcuts.add(VoiceShortcutType.OPEN_SCREEN_SAVER)
        }
        if (normalizedLower.contains("cuaca") || normalizedLower.contains("weather") || normalizedLower.contains("hujan") || normalizedLower.contains("suhu")) {
            shortcuts.add(VoiceShortcutType.OPEN_WEATHER)
        }
        if (normalizedLower.contains("tema") || normalizedLower.contains("wallpaper") || normalizedLower.contains("latar")) {
            shortcuts.add(VoiceShortcutType.CYCLE_THEME)
        }
        return shortcuts
    }

    private fun scoreText(
        query: String,
        tokens: List<String>,
        primary: String,
        secondary: String
    ): Int {
        val primaryLower = primary.lowercase()
        val combinedLower = "$primaryLower ${secondary.lowercase()}"
        val queryLower = query.lowercase()

        if (!tokens.all { token -> combinedLower.contains(token) }) {
            return 0
        }

        return when {
            primaryLower == queryLower -> 100
            primaryLower.startsWith(queryLower) -> 85
            primaryLower.contains(queryLower) -> 70
            combinedLower.contains(queryLower) -> 55
            else -> 35
        }
    }
}
