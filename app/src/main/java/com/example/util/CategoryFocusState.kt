package com.example.util

import com.example.data.model.AppCategory
import com.example.data.model.HomeFilter

data class FocusMemoryEntry(
    val itemKey: String,
    val scrollIndex: Int = 0,
    val parentScrollIndex: Int = 0,
    val label: String = ""
)

object CategoryFocusContext {
    const val SHELF_APPS = "shelf_apps"
    const val SHELF_CHANNELS = "shelf_channels"
    const val SHELF_MATCHES = "shelf_matches"

    fun forAppCategory(category: AppCategory, filter: HomeFilter): String {
        return if (category == AppCategory.ALL) {
            "home_filter_${filter.name}"
        } else {
            "app_cat_${category.name}"
        }
    }

    fun shelfForFilter(filter: HomeFilter): String? = when (filter) {
        HomeFilter.APPS -> SHELF_APPS
        HomeFilter.CHANNELS -> SHELF_CHANNELS
        HomeFilter.MATCHES -> SHELF_MATCHES
        HomeFilter.ALL -> null
    }
}

data class CategoryFocusState(
    val entries: Map<String, FocusMemoryEntry> = emptyMap(),
    val lastActiveContentContextKey: String? = null
) {
    fun record(
        contextKey: String,
        entry: FocusMemoryEntry,
        additionalContextKey: String? = null,
        markAsActiveContent: Boolean = true
    ): CategoryFocusState {
        val updated = entries.toMutableMap()
        updated[contextKey] = entry
        if (!additionalContextKey.isNullOrBlank()) {
            updated[additionalContextKey] = entry
        }
        return copy(
            entries = updated,
            lastActiveContentContextKey = if (markAsActiveContent) contextKey else lastActiveContentContextKey
        )
    }

    fun entryFor(contextKey: String): FocusMemoryEntry? = entries[contextKey]

    fun resolveTarget(
        contextKey: String,
        availableKeys: List<String>
    ): FocusMemoryEntry? {
        if (availableKeys.isEmpty()) return null
        val saved = entries[contextKey] ?: return null
        if (saved.itemKey in availableKeys) {
            val currentIdx = availableKeys.indexOf(saved.itemKey)
            return saved.copy(scrollIndex = currentIdx)
        }
        val clampedIndex = saved.scrollIndex.coerceIn(0, availableKeys.lastIndex)
        return saved.copy(
            itemKey = availableKeys[clampedIndex],
            scrollIndex = clampedIndex
        )
    }

    fun clearContext(contextKey: String): CategoryFocusState {
        if (contextKey !in entries) return this
        return copy(entries = entries - contextKey)
    }
}
