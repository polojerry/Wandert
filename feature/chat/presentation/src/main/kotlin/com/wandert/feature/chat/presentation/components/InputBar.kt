package com.wandert.feature.chat.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wandert.core.designsystem.component.chip.AppSuggestionChip
import com.wandert.core.designsystem.theme.AppTheme

/**
 * Suggestion chips under a divider.
 *
 * @param suggestions Example requests shown as chips, in display order.
 * @param onSuggestionClick Called with a chip's suggestion when one is tapped.
 */
@Composable
internal fun InputBar(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        HorizontalDivider(color = AppTheme.colors.outlineVariant)
        Column(
            Modifier.padding(
                start = AppTheme.spacing.space300,
                end = AppTheme.spacing.space300,
                top = AppTheme.spacing.space300,
                bottom = AppTheme.spacing.space400,
            ),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.space200),
        ) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(AppTheme.semanticSpacing.inlineGap),
            ) {
                suggestions.forEach { suggestion ->
                    AppSuggestionChip(
                        label = suggestion,
                        onClick = { onSuggestionClick(suggestion) },
                    )
                }
            }
        }
    }
}
