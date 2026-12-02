package com.example.data.model

enum class AppCategory(val label: String) {
    ALL("All"),
    ENTERTAINMENT("Entertainment"),
    TOOLS("Tools"),
    GAMES("Games"),
    SYSTEM("System")
}

enum class AppSystemAction {
    OPEN_LAUNCHER_SETTINGS,
    OPEN_ANDROID_SETTINGS,
    OPEN_PLAY_STORE,
    OPEN_SCREEN_SAVER,
    OPEN_WEATHER,
    OPEN_VOICE_SEARCH,
    OPEN_CLOCK_SETTINGS,
    CYCLE_WALLPAPER
}

enum class StreamingIconType {
    MOVIE,
    PLAY,
    FILM,
    SPARKLE,
    SPORTS,
    MUSIC,
    ANDROID_APP,
    SETTINGS,
    GAME,
    TOOL,
    BROWSER,
    WEATHER,
    THEME,
    SYSTEM_OS,
    SEARCH,
    STORE,
    SCREENSAVER,
    CLOCK
}

data class StreamingApp(
    val id: String,
    val name: String,
    val subtitle: String,
    val packageCandidates: List<String>,
    val webUrl: String,
    val containerColorHex: Long,
    val contentColorHex: Long,
    val iconType: StreamingIconType,
    val category: AppCategory = AppCategory.ENTERTAINMENT,
    val systemAction: AppSystemAction? = null,
    val isInstalled: Boolean = false,
    val installedPackage: String? = null
)
