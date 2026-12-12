package com.wandert.feature.chat.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.wandert.core.designsystem.component.chip.AppSuggestionChip
import com.wandert.core.designsystem.component.iconbutton.AppIconButton
import com.wandert.core.designsystem.component.textfield.AppTextField
import com.wandert.core.designsystem.icon.AppIcons
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews
import com.wandert.feature.chat.presentation.R

/**
 * Suggestion chips over the message field and its send button.
 *
 * @param suggestions Example requests shown as chips, in display order.
 * @param text What the user has typed so far.
 * @param onTextChange Called with the new text on every edit.
 * @param onSend Called when the user sends the typed text.
 * @param onSuggestionClick Called with a chip's suggestion when one is tapped.
 */
@Composable
internal fun InputBar(
    suggestions: List<String>,
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppTheme.semanticSpacing.inlineGap),
            ) {
                AppTextField(
                    value = text,
                    onValueChange = onTextChange,
                    placeholder = stringResource(R.string.input_hint),
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                )
                AppIconButton(
                    onClick = onSend,
                    icon = AppIcons.Send,
                    contentDescription = stringResource(R.string.send),
                    enabled = text.isNotBlank(),
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun InputBarEmptyPreview() {
    WandertTheme { Surface { PreviewInputBar(text = "") } }
}

@ThemePreviews
@Composable
private fun InputBarTypedPreview() {
    WandertTheme { Surface { PreviewInputBar(text = "Somewhere quiet?") } }
}

@Composable
private fun PreviewInputBar(text: String) {
    InputBar(
        suggestions = listOf(
            "Easy 2-hour hike, U-Bahn, dog-friendly",
            "Kahlenberg or Hermannskogel?",
        ),
        text = text,
        onTextChange = {},
        onSend = {},
        onSuggestionClick = {},
    )
}
