package com.example.data.model

enum class WallpaperPreset(
    val label: String,
    val description: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long
) {
    MIDNIGHT_AURORA(
        label = "Midnight Aurora",
        description = "Cahaya aurora biru langit di atas gelap elegan",
        primaryHex = 0xFF1B2838,
        secondaryHex = 0xFF070A0E,
        accentHex = 0xFF38BDF8
    ),
    HARAMAIN_EMERALD(
        label = "Haramain Emerald",
        description = "Nuansa zamrud dan emas hangat bertabur bintang",
        primaryHex = 0xFF064E3B,
        secondaryHex = 0xFF041410,
        accentHex = 0xFF10B981
    ),
    SUNSET_STADIUM(
        label = "Sunset Stadium",
        description = "Gradasi senja jingga dan biru malam sinematik",
        primaryHex = 0xFF3B1D36,
        secondaryHex = 0xFF090B14,
        accentHex = 0xFFF59E0B
    ),
    COSMIC_NEBULA(
        label = "Cosmic Nebula",
        description = "Nebula ungu tua & cyan bergerak lembut",
        primaryHex = 0xFF231942,
        secondaryHex = 0xFF080712,
        accentHex = 0xFFA855F7
    ),
    MINIMAL_OBSIDIAN(
        label = "Minimal Obsidian",
        description = "Latar hitam pekat fokus tinggi & hemat daya",
        primaryHex = 0xFF111827,
        secondaryHex = 0xFF05070A,
        accentHex = 0xFF64748B
    ),
    CUSTOM_PHOTO(
        label = "Foto Galeri",
        description = "Gunakan gambar pilihan sendiri dari perangkat",
        primaryHex = 0xFF0F172A,
        secondaryHex = 0xFF05070A,
        accentHex = 0xFF38BDF8
    );

    companion object {
        fun fromName(name: String?): WallpaperPreset {
            return entries.firstOrNull { it.name == name } ?: MIDNIGHT_AURORA
        }
    }
}

data class WallpaperConfig(
    val preset: WallpaperPreset = WallpaperPreset.MIDNIGHT_AURORA,
    val customImageUri: String? = null,
    val dimAlpha: Float = 0.45f
)

enum class ScreenSaverTimeout(
    val label: String,
    val timeoutMillis: Long
) {
    OFF("Mati", 0L),
    ONE_MIN("1 Menit", 60_000L),
    THREE_MIN("3 Menit", 180_000L),
    FIVE_MIN("5 Menit", 300_000L),
    TEN_MIN("10 Menit", 600_000L);

    companion object {
        fun fromName(name: String?): ScreenSaverTimeout {
            return entries.firstOrNull { it.name == name } ?: THREE_MIN
        }
    }
}
