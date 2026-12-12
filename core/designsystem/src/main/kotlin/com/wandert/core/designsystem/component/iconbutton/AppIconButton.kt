package com.wandert.core.designsystem.component.iconbutton

import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.wandert.core.designsystem.icon.AppIcons
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Filled square button for the main icon-only action, such as sending a message. For a labeled
 * action use [com.wandert.core.designsystem.component.button.AppButton].
 *
 * @param onClick Called when the button is tapped.
 * @param icon The icon, from [AppIcons].
 * @param contentDescription What the button does, for screen readers.
 * @param modifier Modifier applied to the button.
 * @param enabled When false, the button is shown disabled and ignores taps.
 */
@Composable
fun AppIconButton(
    onClick: () -> Unit,
    icon: Painter,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    FilledIconButton(
        onClick = onClick,
        modifier = modifier.size(AppIconButtonDefaults.Size),
        enabled = enabled,
        shape = AppTheme.shapes.medium,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = AppTheme.colors.primary),
    ) {
        Icon(icon, contentDescription = contentDescription)
    }
}

/** Default sizes for [AppIconButton]. */
object AppIconButtonDefaults {
    /** Edge length of the button, the minimum touch target. */
    val Size = 48.dp
}

@ThemePreviews
@Composable
private fun AppIconButtonPreview() {
    WandertTheme {
        AppIconButton(
            onClick = {},
            icon = AppIcons.Send,
            contentDescription = "Send",
        )
    }
}

@ThemePreviews
@Composable
private fun AppIconButtonDisabledPreview() {
    WandertTheme {
        AppIconButton(
            onClick = {},
            icon = AppIcons.Send,
            contentDescription = "Send",
            enabled = false,
        )
    }
}
