package com.wandert.core.designsystem.component.button

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wandert.core.designsystem.icon.AppIcons
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Full-width button that leads the user onward, marked by a trailing arrow. Use it for actions
 * inside cards and surfaces. For icon-only actions use
 * [com.wandert.core.designsystem.component.iconbutton.AppIconButton].
 *
 * @param onClick Called when the button is tapped.
 * @param modifier Modifier applied to the button.
 * @param style Visual emphasis of the button.
 * @param enabled When false, the button is shown disabled and ignores taps.
 * @param content The label, usually a Text.
 */
@Composable
fun AppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AppButtonStyle = AppButtonStyle.Filled,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val buttonModifier = modifier
        .fillMaxWidth()
        .heightIn(min = AppButtonDefaults.MinHeight)
    val shape = AppTheme.shapes.medium
    val label: @Composable RowScope.() -> Unit = {
        content()
        Spacer(Modifier.width(AppTheme.semanticSpacing.iconTextGap))
        // The arrow only decorates; the label says what the button does.
        Icon(AppIcons.Send, contentDescription = null)
    }
    when (style) {
        AppButtonStyle.Filled -> Button(
            onClick,
            buttonModifier,
            enabled,
            shape = shape,
            content = label,
        )
        AppButtonStyle.Text -> TextButton(
            onClick,
            buttonModifier,
            enabled,
            shape = shape,
            content = label,
        )
        AppButtonStyle.Outlined -> OutlinedButton(
            onClick,
            buttonModifier,
            enabled,
            shape = shape,
            border = BorderStroke(AppButtonDefaults.BorderWidth, AppTheme.colors.primary),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AppTheme.colors.primary),
            content = label,
        )
    }
}

/** Visual emphasis of an [AppButton]. */
enum class AppButtonStyle {
    /** The one main action of a card or screen. */
    Filled,

    /** Actions next to a filled one, or of equal weight to each other. */
    Outlined,

    /** Low-emphasis actions, such as dismissing something. */
    Text,
}

/** Default sizes for [AppButton]. */
object AppButtonDefaults {
    /** Smallest height, so the whole row stays easy to tap. */
    val MinHeight = 44.dp

    /** Outline of [AppButtonStyle.Outlined]. */
    val BorderWidth = 1.dp
}

@Composable
private fun PreviewButton(style: AppButtonStyle = AppButtonStyle.Filled, enabled: Boolean = true) {
    WandertTheme {
        Surface {
            AppButton(
                onClick = {},
                style = style,
                enabled = enabled,
            ) {
                Text("Start here")
            }
        }
    }
}

@ThemePreviews
@Composable
private fun AppButtonFilledPreview() =
    PreviewButton()

@ThemePreviews
@Composable
private fun AppButtonOutlinedPreview() =
    PreviewButton(AppButtonStyle.Outlined)

@ThemePreviews
@Composable
private fun AppButtonTextPreview() =
    PreviewButton(AppButtonStyle.Text)

@ThemePreviews
@Composable
private fun AppButtonDisabledPreview() =
    PreviewButton(enabled = false)
