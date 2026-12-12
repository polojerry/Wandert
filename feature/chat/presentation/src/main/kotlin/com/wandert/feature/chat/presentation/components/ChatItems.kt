package com.wandert.feature.chat.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews
import com.wandert.feature.chat.presentation.ChatItem

/**
 * The chat column, oldest first: user bubbles. Scrolls to the newest row when one is added.
 *
 * @param items The rows, oldest first.
 */
@Composable
internal fun ChatItems(items: List<ChatItem>, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    LaunchedEffect(items.size) {
        if (items.isNotEmpty()) listState.animateScrollToItem(items.lastIndex)
    }
    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(
            horizontal = AppTheme.semanticSpacing.screenHorizontal,
            vertical = AppTheme.spacing.space100,
        ),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.space400),
    ) {
        items(items, key = { it.id }) { item ->
            when (item) {
                is ChatItem.User -> {
                    UserBubble(item.text)
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun ChatItemsPreview() {
    WandertTheme {
        Surface {
            ChatItems(
                items = listOf(
                    ChatItem.User("0", "Easy 2-hour hike, U-Bahn, dog-friendly"),
                ),
            )
        }
    }
}
