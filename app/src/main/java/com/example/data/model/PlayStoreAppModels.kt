package com.example.data.model

enum class PlayStoreCategory(val label: String) {
    ALL("Semua"),
    STREAMING("Streaming"),
    TV_LOKAL("TV Lokal"),
    OLAHRAGA("Olahraga"),
    MUSIK("Musik"),
    UTILITAS("Utilitas TV")
}

data class PlayStoreCatalogItem(
    val id: String,
    val name: String,
    val developer: String,
    val packageName: String,
    val category: PlayStoreCategory,
    val rating: String,
    val description: String,
    val accentColorHex: Long,
    val isInstalled: Boolean = false,
    val installedVersion: String? = null
)
