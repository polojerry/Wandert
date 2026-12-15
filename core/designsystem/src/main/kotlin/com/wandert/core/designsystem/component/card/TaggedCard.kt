package com.wandert.core.designsystem.component.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Outlined card with a tag sitting on its top border, used by the hike components to
 * show their catalog name.
 *
 * @param tag Name shown on the top border.
 * @param content The card's content, stacked in a column inside the card padding.
 */
@Composable
internal fun TaggedCard(
    tag: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val spacing = AppTheme.spacing
    Box(
        modifier
            .fillMaxWidth()
            .padding(top = spacing.space200),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(
                    color = AppTheme.colors.surfaceContainerLowest,
                    shape = AppTheme.shapes.large,
                ).border(
                    width = AppCardDefaults.BorderWidth,
                    color = AppTheme.colors.outlineVariant,
                    shape = AppTheme.shapes.large,
                ).padding(
                    start = spacing.space300,
                    end = spacing.space300,
                    top = spacing.space400,
                    bottom = spacing.space300,
                ),
            verticalArrangement = Arrangement.spacedBy(spacing.space300),
            content = content,
        )
        Text(
            tag,
            style = AppTheme.dataTypography.wire,
            color = AppTheme.colors.primary,
            modifier = Modifier
                .offset(x = spacing.space300, y = -spacing.space200)
                .background(AppTheme.colors.surfaceContainerLowest)
                .padding(horizontal = spacing.space100),
        )
    }
}

@ThemePreviews
@Composable
private fun TaggedCardPreview() {
    WandertTheme { TaggedCard("TrailProgress") { Text("Content") } }
}
