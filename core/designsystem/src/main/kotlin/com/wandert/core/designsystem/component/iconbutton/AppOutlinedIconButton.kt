package com.wandert.core.designsystem.component.iconbutton

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Outlined square button with a short monospaced mark in the primary colour, for a secondary
 * action in the app bar, such as `{ }` for the wire log. For the main icon-only action, such as
 * sending a message, use [AppIconButton].
 *
 * @param onClick Called when the button is tapped.
 * @param label The mark, one to three characters.
 * @param contentDescription What the button does, for screen readers; read instead of the mark.
 * @param modifier Modifier applied to the button.
 */
@Composable
fun AppOutlinedIconButton(
    onClick: () -> Unit,
    label: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    OutlinedSquare(onClick, modifier) {
        Text(
            text = label,
            style = AppTheme.dataTypography.dataMedium,
            color = AppTheme.colors.primary,
            modifier = Modifier
                .padding(horizontal = AppTheme.spacing.space100)
                .semantics { this.contentDescription = contentDescription },
            // The square keeps its size at a large system font, so the mark shrinks to fit it.
            autoSize = TextAutoSize.StepBased(
                minFontSize = AppOutlinedIconButtonDefaults.MinLabelSize,
                maxFontSize = AppTheme.dataTypography.dataMedium.fontSize,
            ),
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun OutlinedSquare(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    OutlinedIconButton(
        onClick = onClick,
        modifier = modifier.size(AppOutlinedIconButtonDefaults.Size),
        shape = AppTheme.shapes.medium,
        colors = IconButtonDefaults.outlinedIconButtonColors(
            containerColor = AppTheme.colors.surfaceContainer,
            contentColor = AppTheme.colors.onSurface,
        ),
        border = BorderStroke(
            AppOutlinedIconButtonDefaults.BorderWidth,
            AppTheme.colors.outlineVariant,
        ),
        content = content,
    )
}

/** Default sizes for [AppOutlinedIconButton]. */
object AppOutlinedIconButtonDefaults {
    /** Edge length of the button, as in the Topo app bar. */
    val Size = 44.dp

    /** Width of the outline. */
    val BorderWidth = 1.dp

    /** Smallest the mark gets when a large system font would push it out of the square. */
    val MinLabelSize = 6.sp
}

@ThemePreviews
@Composable
private fun AppOutlinedIconButtonPreview() {
    WandertTheme {
        AppOutlinedIconButton(onClick = {}, label = "{ }", contentDescription = "Show wire")
    }
}
