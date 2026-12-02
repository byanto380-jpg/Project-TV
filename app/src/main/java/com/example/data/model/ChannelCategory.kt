package com.example.data.model

enum class ChannelCategory(val label: String) {
    HARAMAIN("Live Mekkah & Madinah"),
    NASIONAL("TV Nasional"),
    OLAHRAGA("Olahraga / Bola"),
    LAINNYA("Lainnya");

    companion object {
        fun fromStorage(value: String): ChannelCategory {
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.label.equals(value, ignoreCase = true)
            } ?: NASIONAL
        }
    }
}
