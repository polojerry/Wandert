package com.wandert.core.designsystem.component.segmentedbutton

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Compact outlined switch between a few exclusive options, with short monospaced labels, such as
 * `script | live` in the app bar. For options that start something use
 * [com.wandert.core.designsystem.component.button.AppButton].
 *
 * @param options The labels, in display order.
 * @param selectedIndex The index in [options] that is on.
 * @param onSelect Called with the index of the option the user taps.
 * @param modifier Modifier applied to the row.
 */
@Composable
fun AppSegmentedButtonRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Not M3's SegmentedButton: it keeps room for a checkmark even without one, which pushed
    // the app bar title onto two lines.
    Row(modifier = modifier.height(AppSegmentedButtonDefaults.Height).selectableGroup()) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Surface(
                selected = selected,
                onClick = { onSelect(index) },
                modifier = Modifier
                    .fillMaxHeight()
                    .semantics { role = Role.RadioButton }
                    // Neighbours share one line instead of drawing two.
                    .offset(x = -AppSegmentedButtonDefaults.BorderWidth * index)
                    .zIndex(if (selected) 1f else 0f),
                shape = SegmentedButtonDefaults.itemShape(index, options.size, AppTheme.shapes.small),
                color = if (selected) AppTheme.colors.onSurface else AppTheme.colors.surface,
                contentColor = if (selected) AppTheme.colors.surface else AppTheme.colors.onSurfaceVariant,
                border = BorderStroke(
                    AppSegmentedButtonDefaults.BorderWidth,
                    if (selected) AppTheme.colors.onSurface else AppTheme.colors.outlineVariant,
                ),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = AppSegmentedButtonDefaults.HorizontalPadding),
                ) {
                    Text(label, style = AppTheme.dataTypography.dataMedium, maxLines = 1)
                }
            }
        }
    }
}

/** Default sizes for [AppSegmentedButtonRow]. */
object AppSegmentedButtonDefaults {
    /** Height of the row, as in the Topo app bar. */
    val Height = 32.dp

    /** Width of the outline. */
    val BorderWidth = 1.dp

    /** Space left and right of each label. */
    val HorizontalPadding = 8.dp
}

@ThemePreviews
@Composable
private fun AppSegmentedButtonRowPreview() {
    WandertTheme {
        AppSegmentedButtonRow(options = listOf("script", "live"), selectedIndex = 0, onSelect = {})
    }
}
