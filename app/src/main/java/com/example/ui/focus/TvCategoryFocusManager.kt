package com.example.ui.focus

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester
import com.example.util.CategoryFocusState
import com.example.util.FocusMemoryEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
class TvCategoryFocusManager(
    private val scope: CoroutineScope,
    initialFocusState: CategoryFocusState,
    private val onPersistFocus: (contextKey: String, entry: FocusMemoryEntry, shelfKey: String?) -> Unit
) {
    var focusState: CategoryFocusState = initialFocusState
        internal set

    private val itemRequesters = mutableMapOf<String, MutableMap<String, FocusRequester>>()
    private val gridContainers = mutableMapOf<String, GridScrollTarget>()
    private val columnContainers = mutableMapOf<String, LazyListState>()
    private val shelfContainers = mutableMapOf<String, ShelfScrollTarget>()

    private var activeRestoreJob: Job? = null

    private data class GridScrollTarget(
        val state: LazyGridState,
        val headerItemCount: Int
    )

    private data class ShelfScrollTarget(
        val parentColumnContextKey: String,
        val parentColumnIndex: Int,
        val rowState: LazyListState
    )

    fun requesterFor(contextKey: String, itemKey: String): FocusRequester {
        val scoped = itemRequesters.getOrPut(contextKey) { mutableMapOf() }
        return scoped.getOrPut(itemKey) { FocusRequester() }
    }

    fun hasSavedFocus(contextKey: String): Boolean {
        return focusState.entryFor(contextKey) != null
    }

    fun getLastFocusedEntry(contextKey: String): FocusMemoryEntry? {
        return focusState.entryFor(contextKey)
    }

    fun registerGridState(
        contextKey: String,
        gridState: LazyGridState,
        headerItemCount: Int
    ) {
        gridContainers[contextKey] = GridScrollTarget(gridState, headerItemCount)
    }

    fun registerColumnState(
        contextKey: String,
        columnState: LazyListState
    ) {
        columnContainers[contextKey] = columnState
    }

    fun registerShelfState(
        shelfKey: String,
        parentColumnContextKey: String,
        parentColumnIndex: Int,
        rowState: LazyListState
    ) {
        shelfContainers[shelfKey] = ShelfScrollTarget(
            parentColumnContextKey = parentColumnContextKey,
            parentColumnIndex = parentColumnIndex,
            rowState = rowState
        )
    }

    fun recordFocus(
        contextKey: String,
        itemKey: String,
        scrollIndex: Int,
        parentScrollIndex: Int = 0,
        label: String = "",
        shelfKey: String? = null
    ) {
        val entry = FocusMemoryEntry(
            itemKey = itemKey,
            scrollIndex = scrollIndex,
            parentScrollIndex = parentScrollIndex,
            label = label
        )
        focusState = focusState.record(
            contextKey = contextKey,
            entry = entry,
            additionalContextKey = shelfKey
        )
        onPersistFocus(contextKey, entry, shelfKey)
    }

    fun restoreContextFocus(
        contextKey: String,
        availableKeys: List<String>,
        fallbackKey: String? = availableKeys.firstOrNull(),
        shelfKeyForItem: ((String) -> String?)? = null,
        onTargetUnavailable: (() -> Unit)? = null
    ) {
        val resolved = focusState.resolveTarget(contextKey, availableKeys)
        val targetKey = resolved?.itemKey ?: fallbackKey
        if (targetKey == null) {
            onTargetUnavailable?.invoke()
            return
        }

        val targetIndex = resolved?.scrollIndex ?: availableKeys.indexOf(targetKey).coerceAtLeast(0)
        val targetParentIndex = resolved?.parentScrollIndex ?: 0
        val shelfKey = shelfKeyForItem?.invoke(targetKey)

        activeRestoreJob?.cancel()
        activeRestoreJob = scope.launch {
            scrollIntoViewIfNeeded(
                contextKey = contextKey,
                targetIndex = targetIndex,
                parentIndex = targetParentIndex,
                shelfKey = shelfKey
            )
            // Try immediately and again after frame settlement in case lazy composition needed a pass.
            if (!tryRequestFocus(contextKey, targetKey)) {
                withFrameNanos { }
                scrollIntoViewIfNeeded(
                    contextKey = contextKey,
                    targetIndex = targetIndex,
                    parentIndex = targetParentIndex,
                    shelfKey = shelfKey
                )
                withFrameNanos { }
                if (!tryRequestFocus(contextKey, targetKey)) {
                    onTargetUnavailable?.invoke()
                }
            }
        }
    }

    fun restoreShelfFocus(
        shelfKey: String,
        availableKeys: List<String>
    ) {
        val resolved = focusState.resolveTarget(shelfKey, availableKeys) ?: return
        activeRestoreJob?.cancel()
        activeRestoreJob = scope.launch {
            val shelfTarget = shelfContainers[shelfKey]
            val parentCtx = shelfTarget?.parentColumnContextKey
            if (shelfTarget != null) {
                runCatching { shelfTarget.rowState.scrollToItem(resolved.scrollIndex) }
            }
            val focusedImmediately = tryRequestFocus(shelfKey, resolved.itemKey) ||
                (parentCtx != null && tryRequestFocus(parentCtx, resolved.itemKey))
            if (!focusedImmediately) {
                withFrameNanos { }
                if (!tryRequestFocus(shelfKey, resolved.itemKey) && parentCtx != null) {
                    tryRequestFocus(parentCtx, resolved.itemKey)
                }
            }
        }
    }

    fun requestFocusOnKey(scopeKey: String, itemKey: String) {
        activeRestoreJob?.cancel()
        activeRestoreJob = scope.launch {
            if (!tryRequestFocus(scopeKey, itemKey)) {
                withFrameNanos { }
                tryRequestFocus(scopeKey, itemKey)
            }
        }
    }

    private suspend fun scrollIntoViewIfNeeded(
        contextKey: String,
        targetIndex: Int,
        parentIndex: Int,
        shelfKey: String?
    ) {
        val gridTarget = gridContainers[contextKey]
        if (gridTarget != null) {
            val layoutInfo = gridTarget.state.layoutInfo
            val absoluteIndex = (gridTarget.headerItemCount + targetIndex).coerceAtLeast(0)
            val isVisible = layoutInfo.visibleItemsInfo.any { it.index == absoluteIndex }
            if (!isVisible) {
                runCatching { gridTarget.state.scrollToItem(absoluteIndex) }
            }
            return
        }

        val columnState = columnContainers[contextKey]
        val shelfTarget = shelfKey?.let { shelfContainers[it] }
        if (columnState != null) {
            val colIndex = shelfTarget?.parentColumnIndex ?: parentIndex
            if (colIndex >= 0) {
                val isColVisible = columnState.layoutInfo.visibleItemsInfo.any { it.index == colIndex }
                if (!isColVisible) {
                    runCatching { columnState.scrollToItem(colIndex) }
                }
            }
        }
        if (shelfTarget != null) {
            val isRowVisible = shelfTarget.rowState.layoutInfo.visibleItemsInfo.any { it.index == targetIndex }
            if (!isRowVisible) {
                runCatching { shelfTarget.rowState.scrollToItem(targetIndex.coerceAtLeast(0)) }
            }
        }
    }

    private fun tryRequestFocus(contextKey: String, itemKey: String): Boolean {
        val requester = itemRequesters[contextKey]?.get(itemKey) ?: return false
        return runCatching { requester.requestFocus() }.isSuccess
    }
}

@Composable
fun rememberTvCategoryFocusManager(
    persistedFocusState: CategoryFocusState,
    onPersistFocus: (contextKey: String, entry: FocusMemoryEntry, shelfKey: String?) -> Unit
): TvCategoryFocusManager {
    val scope = rememberCoroutineScope()
    val manager = remember(scope) {
        TvCategoryFocusManager(
            scope = scope,
            initialFocusState = persistedFocusState,
            onPersistFocus = onPersistFocus
        )
    }
    manager.focusState = persistedFocusState
    return manager
}
