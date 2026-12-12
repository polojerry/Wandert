package com.wandert.core.designsystem.component.chip

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Chip that offers a prepared input, such as a question to ask the agent. For an action that
 * leads onward use [com.wandert.core.designsystem.component.button.AppButton].
 *
 * @param label The input it offers.
 * @param onClick Called when the chip is tapped.
 * @param modifier Modifier applied to the chip.
 */
@Composable
fun AppSuggestionChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SuggestionChip(
        onClick = onClick,
        label = { Text(label, style = AppTheme.dataTypography.dataMedium) },
        modifier = modifier,
        shape = AppTheme.shapes.small,
        colors = SuggestionChipDefaults.suggestionChipColors(
            containerColor = AppTheme.colors.surfaceContainer,
            labelColor = AppTheme.colors.onSurface,
        ),
        border = BorderStroke(AppChipDefaults.BorderWidth, AppTheme.colors.outlineVariant),
    )
}

/** Default sizes for [AppSuggestionChip]. */
object AppChipDefaults {
    /** Outline of the chip. */
    val BorderWidth = 1.dp
}

@ThemePreviews
@Composable
private fun AppSuggestionChipPreview() {
    WandertTheme { AppSuggestionChip("Kahlenberg or Hermannskogel?", onClick = {}) }
}

@ThemePreviews
@Composable
private fun AppSuggestionChipLongPreview() {
    WandertTheme {
        AppSuggestionChip(
            "An easy loop near the Danube with a Heuriger at the end?",
            onClick = {},
        )
    }
}
