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
import androidx.compose.ui.res.stringResource
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews
import com.wandert.feature.chat.presentation.ChatItem
import com.wandert.feature.chat.presentation.R

/**
 * The chat column, oldest first: user bubbles and the agent's replies, with the thinking row at the
 * end while the agent works. Scrolls to the newest row when one is added.
 *
 * @param items The rows, oldest first.
 * @param isThinking Whether to show the thinking row at the end.
 */
@Composable
internal fun ChatItems(
    items: List<ChatItem>,
    isThinking: Boolean,
    modifier: Modifier = Modifier,
) {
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
                is ChatItem.AgentText -> {
                    AgentText(item.text)
                }
                is ChatItem.Unavailable -> {
                    AgentText(stringResource(R.string.agent_unavailable))
                }
            }
        }
        if (isThinking) item(key = "thinking") { ThinkingRow() }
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
                    ChatItem.AgentText("1", "Kahlenberg is the easier one: two hours from the U4."),
                    ChatItem.User("2", "Recommend a hiking boot"),
                    ChatItem.Unavailable("3"),
                ),
                isThinking = true,
            )
        }
    }
}
