package com.wandert.core.designsystem.component.textfield

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Single-line text input in the data font, such as the chat's message field.
 *
 * For picking a prepared input use [com.wandert.core.designsystem.component.chip.AppSuggestionChip].
 *
 * @param value The current text.
 * @param onValueChange Called with the new text on every edit.
 * @param placeholder Hint shown while the field is empty.
 * @param modifier Modifier applied to the field.
 * @param keyboardOptions Keyboard type and action key.
 * @param keyboardActions What the keyboard's action key does.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = { Text(placeholder, style = AppTheme.dataTypography.dataMedium) },
        textStyle = AppTheme.dataTypography.dataMedium,
        shape = AppTheme.shapes.medium,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
    )
}

@ThemePreviews
@Composable
private fun AppTextFieldEmptyPreview() {
    WandertTheme {
        Surface {
            AppTextField(
                value = "",
                onValueChange = {},
                placeholder = "> ask about a hike",
            )
        }
    }
}

@ThemePreviews
@Composable
private fun AppTextFieldFilledPreview() {
    WandertTheme {
        Surface {
            AppTextField(
                value = "Easy 2-hour hike",
                onValueChange = {},
                placeholder = "> ask about a hike",
            )
        }
    }
}
