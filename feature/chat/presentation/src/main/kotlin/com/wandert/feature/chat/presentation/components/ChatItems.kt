package com.wandert.feature.chat.presentation.components

import androidx.a2ui.model.processor.A2uiSurfaceModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.material3.a2ui.A2uiSurface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews
import com.wandert.feature.chat.presentation.ChatItem

/**
 * The chat column, oldest first: user bubbles and agent surfaces, with the thinking row at the end
 * while the agent works. Scrolls to the newest row when one is added.
 *
 * @param items The rows, oldest first.
 * @param surfaces The agent's surfaces alive right now; an agent row without one draws nothing.
 * @param isThinking Whether to show the thinking row at the end.
 */
@Composable
internal fun ChatItems(
    items: List<ChatItem>,
    surfaces: List<A2uiSurfaceModel>,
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
                is ChatItem.Agent -> {
                    surfaces
                        .firstOrNull { it.id == item.surfaceId }
                        ?.let { surface ->
                            // Keyed on the instance: a recreated surface must not reuse
                            // the deleted one's composition.
                            key(surface) {
                                SurfaceFrame(surface.id) {
                                    A2uiSurface(
                                        surfaceModel = surface,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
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
                ),
                // No surfaces: the processor creates them, so a preview can't.
                surfaces = emptyList(),
                isThinking = true,
            )
        }
    }
}
