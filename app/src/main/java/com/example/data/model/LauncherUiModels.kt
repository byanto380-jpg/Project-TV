package com.example.data.model

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class HomeFilter(val label: String) {
    ALL("Semua"),
    CHANNELS("TV & Haramain"),
    MATCHES("Sepak Bola"),
    APPS("Aplikasi")
}

enum class GridDensity(
    val label: String,
    val channelMinWidth: Dp,
    val matchMinWidth: Dp,
    val appMinWidth: Dp
) {
    COMPACT("Padat", 170.dp, 250.dp, 140.dp),
    COMFORTABLE("Nyaman", 205.dp, 290.dp, 165.dp),
    LARGE("Besar (TV)", 245.dp, 340.dp, 190.dp);

    companion object {
        fun fromName(name: String?): GridDensity {
            return entries.firstOrNull { it.name == name } ?: COMFORTABLE
        }
    }
}
