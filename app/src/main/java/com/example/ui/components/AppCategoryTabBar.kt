package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppCategory
import com.example.data.model.StreamingApp
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HaramainEmerald
import com.example.ui.theme.HijriGold
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay

@Composable
fun AppCategoryTabBar(
    selectedCategory: AppCategory,
    apps: List<StreamingApp>,
    onSelectCategory: (AppCategory) -> Unit,
    modifier: Modifier = Modifier,
    tabFocusRequesters: Map<AppCategory, FocusRequester> = emptyMap(),
    savedContextCategories: Set<AppCategory> = emptySet(),
    onEnterCategoryContent: ((AppCategory) -> Unit)? = null,
    firstTabFocusRequester: FocusRequester? = null
) {
    val listState = rememberLazyListState()
    var containerHasFocus by remember { mutableStateOf(false) }
    var focusedTab by remember { mutableStateOf<AppCategory?>(null) }

    // Scroll active tab into view when category changes externally (e.g. BackHandler).
    LaunchedEffect(selectedCategory) {
        val index = AppCategory.entries.indexOf(selectedCategory)
        if (index >= 0) {
            runCatching { listState.animateScrollToItem(index) }
        }
    }

    // Debounced auto-switch when browsing horizontally across category tabs with D-pad.
    LaunchedEffect(focusedTab, containerHasFocus) {
        val target = focusedTab
        if (containerHasFocus && target != null && target != selectedCategory) {
            delay(100L)
            if (containerHasFocus && focusedTab == target) {
                onSelectCategory(target)
            }
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier
            .onFocusChanged { state ->
                containerHasFocus = state.hasFocus
                if (!state.hasFocus) {
                    focusedTab = null
                }
            }
            .background(CardSurface.copy(alpha = 0.56f), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0x20FFFFFF), RoundedCornerShape(16.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp)
            .testTag("app_category_tab_bar"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        itemsIndexed(AppCategory.entries, key = { _, cat -> cat.name }) { _, category ->
            val isSelected = category == selectedCategory
            val hasSavedContext = category in savedContextCategories
            val count = if (category == AppCategory.ALL) {
                apps.size
            } else {
                apps.count { it.category == category }
            }
            val (icon, categoryAccent) = when (category) {
                AppCategory.ALL -> Icons.Rounded.Apps to SkyAccent
                AppCategory.ENTERTAINMENT -> Icons.Rounded.LiveTv to SkyAccent
                AppCategory.TOOLS -> Icons.Rounded.Build to HaramainEmerald
                AppCategory.GAMES -> Icons.Rounded.SportsEsports to Color(0xFFA78BFA)
                AppCategory.SYSTEM -> Icons.Rounded.SettingsApplications to HijriGold
            }

            val containerColor by animateColorAsState(
                targetValue = if (isSelected) categoryAccent.copy(alpha = 0.22f) else Color.Transparent,
                animationSpec = tween(durationMillis = 180),
                label = "tabBg_${category.name}"
            )
            val indicatorWidth by animateDpAsState(
                targetValue = if (isSelected) 26.dp else 0.dp,
                animationSpec = tween(durationMillis = 200),
                label = "tabIndicator_${category.name}"
            )

            val requester = tabFocusRequesters[category]
                ?: if (category == AppCategory.ALL) firstTabFocusRequester else null

            val itemModifier = Modifier
                .defaultMinSize(minHeight = 44.dp)
                .let { base ->
                    if (requester != null) base.focusRequester(requester) else base
                }
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown &&
                        keyEvent.key == Key.DirectionDown &&
                        onEnterCategoryContent != null
                    ) {
                        if (category != selectedCategory) {
                            focusedTab = category
                            onSelectCategory(category)
                        }
                        onEnterCategoryContent(category)
                        true
                    } else {
                        false
                    }
                }
                .testTag("tab_category_${category.name.lowercase()}")

            TvFocusableCard(
                onClick = {
                    val wasAlreadySelected = category == selectedCategory
                    focusedTab = category
                    if (!wasAlreadySelected) {
                        onSelectCategory(category)
                    } else {
                        onEnterCategoryContent?.invoke(category)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                containerColor = containerColor,
                unfocusedBorderColor = if (isSelected) categoryAccent.copy(alpha = 0.60f) else Color.Transparent,
                focusedScale = 1.03f,
                onFocusChange = { isNowFocused ->
                    if (isNowFocused) {
                        if (!containerHasFocus && category != selectedCategory) {
                            // Focus entered the tab bar from outside (e.g., Up from content grid):
                            // redirect to the currently active category tab instead of a spatial neighbor.
                            val selectedRequester = tabFocusRequesters[selectedCategory]
                            if (selectedRequester != null) {
                                focusedTab = selectedCategory
                                runCatching { selectedRequester.requestFocus() }
                            } else {
                                focusedTab = category
                            }
                        } else {
                            focusedTab = category
                        }
                    }
                },
                modifier = itemModifier
            ) { isFocused ->
                Column(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = category.label,
                            tint = if (isSelected || isFocused) categoryAccent else categoryAccent.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) TextPrimary else TextPrimary.copy(alpha = 0.86f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) categoryAccent.copy(alpha = 0.18f) else Color(0x16FFFFFF),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            if (hasSavedContext) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .background(categoryAccent, CircleShape)
                                )
                            }
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) categoryAccent else TextMuted
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(indicatorWidth)
                            .height(2.5.dp)
                            .background(
                                color = if (isSelected) categoryAccent else Color.Transparent,
                                shape = RoundedCornerShape(999.dp)
                            )
                    )
                }
            }
        }
    }
}
