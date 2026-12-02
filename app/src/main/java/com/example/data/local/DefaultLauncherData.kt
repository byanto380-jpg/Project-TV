package com.example.data.local

import com.example.data.model.AppCategory
import com.example.data.model.AppSystemAction
import com.example.data.model.ChannelCategory
import com.example.data.model.CitySearchResult
import com.example.data.model.FootballMatch
import com.example.data.model.PlayStoreCatalogItem
import com.example.data.model.PlayStoreCategory
import com.example.data.model.PrayerTimes
import com.example.data.model.StreamingApp
import com.example.data.model.StreamingIconType
import com.example.data.model.TvChannel

object DefaultLauncherData {

    val defaultChannels = listOf(
        TvChannel(
            name = "Live Mekkah (Al-Quran TV)",
            category = ChannelCategory.HARAMAIN.name,
            streamUrl = "https://www.youtube.com/embed/live_stream?channel=UC4R8DWoMoI7CAwX8_LjQHig&autoplay=1",
            subtitle = "Masjidil Haram • Live 24 Jam",
            sortOrder = 1
        ),
        TvChannel(
            name = "Live Madinah (Al-Sunnah TV)",
            category = ChannelCategory.HARAMAIN.name,
            streamUrl = "https://www.youtube.com/embed/live_stream?channel=UC7-vK2p_g3gK7p0_7Q1gQ3A&autoplay=1",
            subtitle = "Masjid Nabawi • Live 24 Jam",
            sortOrder = 2
        ),
        TvChannel(
            name = "TVRI Nasional",
            category = ChannelCategory.NASIONAL.name,
            streamUrl = "https://ott-balancer.tvri.go.id/live/eds/Nasional/hls/Nasional.m3u8",
            subtitle = "HLS Live TV",
            sortOrder = 3
        ),
        TvChannel(
            name = "TVRI Sport",
            category = ChannelCategory.OLAHRAGA.name,
            streamUrl = "https://ott-balancer.tvri.go.id/live/eds/SportHD/hls/SportHD.m3u8",
            subtitle = "HLS Olahraga HD",
            sortOrder = 4
        ),
        TvChannel(
            name = "RCTI",
            category = ChannelCategory.NASIONAL.name,
            streamUrl = "https://www.rctiplus.com/tv/rcti",
            subtitle = "Portal Live TV",
            sortOrder = 5
        ),
        TvChannel(
            name = "SCTV",
            category = ChannelCategory.NASIONAL.name,
            streamUrl = "https://www.vidio.com/live/204-sctv",
            subtitle = "Portal Live TV",
            sortOrder = 6
        ),
        TvChannel(
            name = "Indosiar",
            category = ChannelCategory.NASIONAL.name,
            streamUrl = "https://www.vidio.com/live/205-indosiar",
            subtitle = "Portal Live TV",
            sortOrder = 7
        ),
        TvChannel(
            name = "Trans7",
            category = ChannelCategory.NASIONAL.name,
            streamUrl = "https://www.transtv.co.id/live/trans7",
            subtitle = "Portal Live TV",
            sortOrder = 8
        )
    )

    val defaultMatches = listOf(
        FootballMatch(
            teams = "Indonesia vs Jepang",
            scheduleTime = "19:30 WIB",
            channelName = "RCTI",
            isLive = true,
            streamUrl = "https://www.rctiplus.com/tv/rcti"
        ),
        FootballMatch(
            teams = "Arsenal vs Chelsea",
            scheduleTime = "03:00 WIB",
            channelName = "Champions TV",
            isLive = true,
            streamUrl = "https://www.vidio.com/categories/33-premier-league"
        ),
        FootballMatch(
            teams = "Real Madrid vs Barcelona",
            scheduleTime = "03:00 WIB",
            channelName = "beIN Sports",
            isLive = false,
            streamUrl = "https://www.vidio.com/categories/42-la-liga"
        )
    )

    val defaultPrayerTimes = PrayerTimes(
        id = 1,
        subuh = "04:12",
        dzuhur = "11:48",
        ashar = "15:12",
        maghrib = "17:58",
        isya = "19:12"
    )

    val cityPresets = listOf(
        CitySearchResult("Jakarta", "DKI Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        CitySearchResult("Surabaya", "Jawa Timur", "Indonesia", -7.2575, 112.7521, "Asia/Jakarta"),
        CitySearchResult("Bandung", "Jawa Barat", "Indonesia", -6.9175, 107.6191, "Asia/Jakarta"),
        CitySearchResult("Medan", "Sumatera Utara", "Indonesia", 3.5952, 98.6722, "Asia/Jakarta"),
        CitySearchResult("Semarang", "Jawa Tengah", "Indonesia", -6.9667, 110.4167, "Asia/Jakarta"),
        CitySearchResult("Yogyakarta", "DI Yogyakarta", "Indonesia", -7.7956, 110.3695, "Asia/Jakarta"),
        CitySearchResult("Palembang", "Sumatera Selatan", "Indonesia", -2.9761, 104.7754, "Asia/Jakarta"),
        CitySearchResult("Makassar", "Sulawesi Selatan", "Indonesia", -5.1477, 119.4327, "Asia/Makassar"),
        CitySearchResult("Denpasar", "Bali", "Indonesia", -8.6705, 115.2126, "Asia/Makassar"),
        CitySearchResult("Balikpapan", "Kalimantan Timur", "Indonesia", -1.2379, 116.8529, "Asia/Makassar"),
        CitySearchResult("Jayapura", "Papua", "Indonesia", -2.5337, 140.7181, "Asia/Jayapura"),
        CitySearchResult("Mekkah", "Makkah", "Arab Saudi", 21.4225, 39.8262, "Asia/Riyadh"),
        CitySearchResult("Madinah", "Al-Madinah", "Arab Saudi", 24.4672, 39.6112, "Asia/Riyadh")
    )

    val curatedStreamingApps = listOf(
        // Entertainment
        StreamingApp(
            id = "netflix",
            name = "Netflix",
            subtitle = "Film & Serial",
            packageCandidates = listOf("com.netflix.ninja", "com.netflix.mediaclient"),
            webUrl = "https://www.netflix.com",
            containerColorHex = 0xFFE50914,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.MOVIE,
            category = AppCategory.ENTERTAINMENT
        ),
        StreamingApp(
            id = "youtube",
            name = "YouTube",
            subtitle = "Video & Live",
            packageCandidates = listOf("com.google.android.youtube.tv", "com.google.android.youtube"),
            webUrl = "https://www.youtube.com/tv",
            containerColorHex = 0xFFF8FAFC,
            contentColorHex = 0xFF0F172A,
            iconType = StreamingIconType.PLAY,
            category = AppCategory.ENTERTAINMENT
        ),
        StreamingApp(
            id = "prime_video",
            name = "Prime Video",
            subtitle = "Amazon Originals",
            packageCandidates = listOf("com.amazon.amazonvideo.livingroom", "com.amazon.avod.thirdpartyclient"),
            webUrl = "https://www.primevideo.com",
            containerColorHex = 0xFF00A8E1,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.FILM,
            category = AppCategory.ENTERTAINMENT
        ),
        StreamingApp(
            id = "disney",
            name = "Disney+",
            subtitle = "Hotstar & Keluarga",
            packageCandidates = listOf("in.startv.hotstar.dplus", "in.startv.hotstar", "com.disney.disneyplus"),
            webUrl = "https://www.hotstar.com",
            containerColorHex = 0xFF113CCF,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.SPARKLE,
            category = AppCategory.ENTERTAINMENT
        ),
        StreamingApp(
            id = "vidio",
            name = "Vidio",
            subtitle = "Bola & TV Lokal",
            packageCandidates = listOf("com.vidio.android.tv", "com.vidio.android"),
            webUrl = "https://www.vidio.com",
            containerColorHex = 0xFFED1C24,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.SPORTS,
            category = AppCategory.ENTERTAINMENT
        ),
        StreamingApp(
            id = "spotify",
            name = "Spotify",
            subtitle = "Musik & Podcast",
            packageCandidates = listOf("com.spotify.tv.android", "com.spotify.music"),
            webUrl = "https://open.spotify.com",
            containerColorHex = 0xFF1DB954,
            contentColorHex = 0xFF07130B,
            iconType = StreamingIconType.MUSIC,
            category = AppCategory.ENTERTAINMENT
        ),
        StreamingApp(
            id = "twitch",
            name = "Twitch TV",
            subtitle = "Live Gaming & Esports",
            packageCandidates = listOf("tv.twitch.android.app", "tv.twitch.bottest"),
            webUrl = "https://www.twitch.tv",
            containerColorHex = 0xFF6D28D9,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.PLAY,
            category = AppCategory.ENTERTAINMENT
        ),

        // Tools
        StreamingApp(
            id = "tool_playstore",
            name = "Play Store TV",
            subtitle = "Katalog & Unduh App",
            packageCandidates = listOf("com.android.vending"),
            webUrl = "https://play.google.com/store/apps",
            containerColorHex = 0xFF065F46,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.STORE,
            category = AppCategory.TOOLS,
            systemAction = AppSystemAction.OPEN_PLAY_STORE,
            isInstalled = true
        ),
        StreamingApp(
            id = "tool_voice_search",
            name = "Cari Suara",
            subtitle = "Perintah Mikrofon TV",
            packageCandidates = emptyList(),
            webUrl = "",
            containerColorHex = 0xFF0369A1,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.SEARCH,
            category = AppCategory.TOOLS,
            systemAction = AppSystemAction.OPEN_VOICE_SEARCH,
            isInstalled = true
        ),
        StreamingApp(
            id = "tool_weather",
            name = "Prakiraan Cuaca",
            subtitle = "Suhu & Animasi Live",
            packageCandidates = emptyList(),
            webUrl = "",
            containerColorHex = 0xFF0F766E,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.WEATHER,
            category = AppCategory.TOOLS,
            systemAction = AppSystemAction.OPEN_WEATHER,
            isInstalled = true
        ),
        StreamingApp(
            id = "vlc_player",
            name = "VLC Player",
            subtitle = "Pemutar IPTV & Lokal",
            packageCandidates = listOf("org.videolan.vlc"),
            webUrl = "https://www.videolan.org/vlc/",
            containerColorHex = 0xFFC2410C,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.TOOL,
            category = AppCategory.TOOLS
        ),
        StreamingApp(
            id = "tv_browser",
            name = "TV Browser",
            subtitle = "Jelajah Web Layar Besar",
            packageCandidates = listOf("com.tcl.browser", "com.android.chrome", "com.internet.tvbrowser"),
            webUrl = "https://www.google.com",
            containerColorHex = 0xFF1D4ED8,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.BROWSER,
            category = AppCategory.TOOLS
        ),

        // Games
        StreamingApp(
            id = "game_play_games",
            name = "Play Games",
            subtitle = "Koleksi Game Android TV",
            packageCandidates = listOf("com.google.android.play.games"),
            webUrl = "https://play.google.com/store/games",
            containerColorHex = 0xFF15803D,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.GAME,
            category = AppCategory.GAMES
        ),
        StreamingApp(
            id = "game_geforce_now",
            name = "GeForce NOW",
            subtitle = "Cloud Gaming PC TV",
            packageCandidates = listOf("com.nvidia.geforcenow"),
            webUrl = "https://play.geforcenow.com",
            containerColorHex = 0xFF3F6212,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.GAME,
            category = AppCategory.GAMES
        ),
        StreamingApp(
            id = "game_xbox_cloud",
            name = "Xbox Cloud",
            subtitle = "Main Konsol via Browser",
            packageCandidates = listOf("com.gamepass", "com.microsoft.xcloud"),
            webUrl = "https://www.xbox.com/play",
            containerColorHex = 0xFF166534,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.GAME,
            category = AppCategory.GAMES
        ),
        StreamingApp(
            id = "game_poki_arcade",
            name = "Poki Arcade",
            subtitle = "Mini Game Instan TV",
            packageCandidates = emptyList(),
            webUrl = "https://poki.com",
            containerColorHex = 0xFF0E7490,
            contentColorHex = 0xFFFFFFFF,
            iconType = StreamingIconType.GAME,
            category = AppCategory.GAMES
        ),

        // System
        StreamingApp(
            id = "sys_launcher_settings",
            name = "Setelan TV",
            subtitle = "Channel, Adzan & Grid",
            packageCandidates = emptyList(),
            webUrl = "",
            containerColorHex = 0xFF334155,
            contentColorHex = 0xFFF8FAFC,
            iconType = StreamingIconType.SETTINGS,
            category = AppCategory.SYSTEM,
            systemAction = AppSystemAction.OPEN_LAUNCHER_SETTINGS,
            isInstalled = true
        ),
        StreamingApp(
            id = "sys_android_settings",
            name = "Sistem Android",
            subtitle = "Wi-Fi, Bluetooth & Display",
            packageCandidates = listOf("com.android.tv.settings", "com.android.settings"),
            webUrl = "",
            containerColorHex = 0xFF1E293B,
            contentColorHex = 0xFFF8FAFC,
            iconType = StreamingIconType.SYSTEM_OS,
            category = AppCategory.SYSTEM,
            systemAction = AppSystemAction.OPEN_ANDROID_SETTINGS,
            isInstalled = true
        ),
        StreamingApp(
            id = "sys_screensaver",
            name = "Screen Saver",
            subtitle = "Mode OLED Anti Burn-in",
            packageCandidates = emptyList(),
            webUrl = "",
            containerColorHex = 0xFF1E1B4B,
            contentColorHex = 0xFFF8FAFC,
            iconType = StreamingIconType.SCREENSAVER,
            category = AppCategory.SYSTEM,
            systemAction = AppSystemAction.OPEN_SCREEN_SAVER,
            isInstalled = true
        ),
        StreamingApp(
            id = "sys_clock_config",
            name = "Jam Digital",
            subtitle = "Gaya Neon, Flip & Zona",
            packageCandidates = emptyList(),
            webUrl = "",
            containerColorHex = 0xFF0F172A,
            contentColorHex = 0xFFF8FAFC,
            iconType = StreamingIconType.CLOCK,
            category = AppCategory.SYSTEM,
            systemAction = AppSystemAction.OPEN_CLOCK_SETTINGS,
            isInstalled = true
        ),
        StreamingApp(
            id = "sys_wallpaper_theme",
            name = "Tema Wallpaper",
            subtitle = "Ganti Latar Animasi",
            packageCandidates = emptyList(),
            webUrl = "",
            containerColorHex = 0xFF4C1D95,
            contentColorHex = 0xFFF8FAFC,
            iconType = StreamingIconType.THEME,
            category = AppCategory.SYSTEM,
            systemAction = AppSystemAction.CYCLE_WALLPAPER,
            isInstalled = true
        )
    )

    val playStoreCatalog = listOf(
        PlayStoreCatalogItem(
            id = "ps_vending",
            name = "Google Play Store",
            developer = "Google LLC",
            packageName = "com.android.vending",
            category = PlayStoreCategory.UTILITAS,
            rating = "4.8",
            description = "Buka atau periksa pembaruan versi terbaru Google Play Store TV.",
            accentColorHex = 0xFF0EA5E9
        ),
        PlayStoreCatalogItem(
            id = "ps_youtube_tv",
            name = "YouTube for Android TV",
            developer = "Google LLC",
            packageName = "com.google.android.youtube.tv",
            category = PlayStoreCategory.STREAMING,
            rating = "4.7",
            description = "Streaming video 4K, live berita, dan kajian di layar TV.",
            accentColorHex = 0xFFEF4444
        ),
        PlayStoreCatalogItem(
            id = "ps_netflix_tv",
            name = "Netflix (Android TV)",
            developer = "Netflix, Inc.",
            packageName = "com.netflix.ninja",
            category = PlayStoreCategory.STREAMING,
            rating = "4.6",
            description = "Film, serial original, dan dokumenter resolusi Ultra HD.",
            accentColorHex = 0xFFE50914
        ),
        PlayStoreCatalogItem(
            id = "ps_vidio",
            name = "Vidio: Sports, TV & Series",
            developer = "Vidio.com",
            packageName = "com.vidio.android",
            category = PlayStoreCategory.OLAHRAGA,
            rating = "4.5",
            description = "Live Premier League, UCL, BRI Liga 1, serta SCTV & Indosiar.",
            accentColorHex = 0xFFED1C24
        ),
        PlayStoreCatalogItem(
            id = "ps_rctiplus",
            name = "RCTI+ Superapp",
            developer = "MNC Digital",
            packageName = "com.fta.rctitv",
            category = PlayStoreCategory.TV_LOKAL,
            rating = "4.4",
            description = "Siaran langsung RCTI, MNCTV, GTV, iNews, dan siaran bola Timnas.",
            accentColorHex = 0xFF2563EB
        ),
        PlayStoreCatalogItem(
            id = "ps_visionplus",
            name = "Vision+ TV & Sports",
            developer = "MNC Vision",
            packageName = "com.visionplus.android",
            category = PlayStoreCategory.OLAHRAGA,
            rating = "4.4",
            description = "Channel TV Nasional, AFC, MotoGP, dan saluran hiburan premium.",
            accentColorHex = 0xFF0284C7
        ),
        PlayStoreCatalogItem(
            id = "ps_disney",
            name = "Disney+ Hotstar",
            developer = "Disney",
            packageName = "in.startv.hotstar",
            category = PlayStoreCategory.STREAMING,
            rating = "4.5",
            description = "Disney, Pixar, Marvel, Star Wars, dan drama Asia.",
            accentColorHex = 0xFF1D4ED8
        ),
        PlayStoreCatalogItem(
            id = "ps_prime",
            name = "Amazon Prime Video",
            developer = "Amazon Mobile LLC",
            packageName = "com.amazon.amazonvideo.livingroom",
            category = PlayStoreCategory.STREAMING,
            rating = "4.5",
            description = "Ribuan film & serial Amazon Originals untuk TV.",
            accentColorHex = 0xFF00A8E1
        ),
        PlayStoreCatalogItem(
            id = "ps_spotify_tv",
            name = "Spotify: Music & Podcasts",
            developer = "Spotify AB",
            packageName = "com.spotify.tv.android",
            category = PlayStoreCategory.MUSIK,
            rating = "4.7",
            description = "Putar musik, murottal, dan podcast dengan kendali D-pad.",
            accentColorHex = 0xFF1DB954
        ),
        PlayStoreCatalogItem(
            id = "ps_vlc",
            name = "VLC for Android",
            developer = "Videolabs",
            packageName = "org.videolan.vlc",
            category = PlayStoreCategory.UTILITAS,
            rating = "4.8",
            description = "Pemutar media universal untuk IPTV, MKV, MP4 & jaringan lokal.",
            accentColorHex = 0xFFF97316
        ),
        PlayStoreCatalogItem(
            id = "ps_kodi",
            name = "Kodi Media Center",
            developer = "XBMC Foundation",
            packageName = "org.xbmc.kodi",
            category = PlayStoreCategory.UTILITAS,
            rating = "4.4",
            description = "Pusat hiburan home theater dengan dukungan penuh remote TV.",
            accentColorHex = 0xFF06B6D4
        ),
        PlayStoreCatalogItem(
            id = "ps_sendfiles",
            name = "Send Files to TV",
            developer = "Yablio",
            packageName = "com.yablio.sendfilestotv",
            category = PlayStoreCategory.UTILITAS,
            rating = "4.6",
            description = "Kirim file APK, video, dan wallpaper dari HP ke Smart TV via WiFi.",
            accentColorHex = 0xFF10B981
        )
    )
}
