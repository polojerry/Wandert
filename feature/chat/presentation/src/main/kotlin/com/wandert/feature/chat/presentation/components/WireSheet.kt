package com.wandert.feature.chat.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.wandert.core.designsystem.component.bottomsheet.AppModalBottomSheet
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews
import com.wandert.feature.chat.presentation.R
import com.wandert.feature.chat.presentation.wire.Wire

/**
 * "Show wire": every captured inbound (↓) and outbound (↑) message, newest last.
 * Tap a line for its raw JSON. Opens at the newest, and follows new ones until the user
 * drags the list or taps a line; scrolling back to the end follows again.
 */
@Composable
internal fun WireSheet(wire: Wire, onDismiss: () -> Unit) {
    val entries = wire.entries
    val listState = rememberLazyListState()
    // A walk adds a line every second: don't pull the user away from one they are reading.
    var follow by rememberSaveable { mutableStateOf(true) }
    val isDragged by listState.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(isDragged) {
        if (isDragged) follow = false
    }
    LaunchedEffect(listState.isScrollInProgress) {
        // Before its first layout the list always claims to be at the end, also after a rotation.
        val isLaidOut = listState.layoutInfo.totalItemsCount > 0
        if (isLaidOut && !listState.isScrollInProgress && !listState.canScrollForward) follow = true
    }
    // The height too: the sheet's insets shrink the list after it opens, which would hide the newest line.
    val viewportEnd by remember { derivedStateOf { listState.layoutInfo.viewportEndOffset } }
    LaunchedEffect(entries.size, viewportEnd) {
        if (follow && entries.isNotEmpty()) listState.scrollToItem(entries.lastIndex)
    }

    AppModalBottomSheet(onDismiss) {
        Column(
            Modifier
                .padding(horizontal = AppTheme.semanticSpacing.dialogPadding)
                .padding(bottom = AppTheme.semanticSpacing.dialogPadding),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.space400),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.wire_title), style = AppTheme.typography.titleLarge)
                Text(
                    stringResource(
                        R.string.wire_count,
                        wire.inCount.toString(),
                        wire.outCount.toString(),
                    ),
                    style = AppTheme.dataTypography.wire,
                    color = AppTheme.colors.onSurfaceVariant,
                )
            }
            LazyColumn(state = listState) {
                items(entries) { entry -> WireRow(entry, onToggle = { follow = false }) }
            }
        }
    }
}

@Composable
private fun WireRow(entry: Wire.Entry, onToggle: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .clickable {
                expanded = !expanded
                onToggle()
            }.padding(vertical = AppTheme.spacing.space200),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.space200),
    ) {
        Text(
            "${if (entry.outbound) "↑" else "↓"} ${entry.summary}",
            style = AppTheme.dataTypography.wire,
            color = if (entry.outbound) AppTheme.colors.primary else AppTheme.colors.onSurfaceVariant,
            // A malformed line is its own summary: one line here, the whole text when expanded.
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (expanded) {
            // Indented, but only whitespace changes: every key, value and escape is
            // what went over the wire.
            Text(
                entry.pretty,
                style = AppTheme.dataTypography.wire,
                color = AppTheme.colors.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = AppTheme.colors.surfaceContainer,
                        shape = AppTheme.shapes.small,
                    ).padding(AppTheme.spacing.space300),
            )
        }
    }
    HorizontalDivider(color = AppTheme.colors.outlineVariant)
}

@ThemePreviews
@Composable
private fun WireSheetPreview() {
    WandertTheme {
        WireSheet(
            Wire()
                .received("""{"version":"v0.9.1","createSurface":{"surfaceId":"reply1"}}""")
                .sent("""{"version":"v0.9.1","action":{"name":"start_hike","surfaceId":"reply1"}}"""),
            onDismiss = {},
        )
    }
}

@ThemePreviews
@Composable
private fun WireSheetEmptyPreview() {
    WandertTheme { WireSheet(Wire(), onDismiss = {}) }
}
