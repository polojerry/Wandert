package com.wandert.core.designsystem.component.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wandert.core.designsystem.R
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Outlined card that groups the content of one thing, such as one trail. Use it inside a surface
 * or list. For a photo that failed or is still loading, use
 * [com.wandert.core.designsystem.component.imageplaceholder.AppImagePlaceholder].
 *
 * @param modifier Modifier applied to the card.
 * @param loading Shows a spinner instead of [content].
 * @param errorMessage Why the content can't be shown. When set, it replaces [content].
 * @param contentDescription Describes the whole card to screen readers. Leave null when its content speaks for itself.
 * @param content The card's content, inside the card padding.
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    errorMessage: String? = null,
    contentDescription: String? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = contentDescription
            ?.let { label -> modifier.semantics { this.contentDescription = label } }
            ?: modifier,
        color = AppTheme.colors.surfaceContainerLowest,
        border = BorderStroke(AppCardDefaults.BorderWidth, AppTheme.colors.outlineVariant),
        shape = AppTheme.shapes.large,
    ) {
        // Min constraints pass through, so content fills a card that its row stretched.
        Box(
            Modifier.padding(AppTheme.semanticSpacing.cardPadding),
            propagateMinConstraints = true,
        ) {
            when {
                loading -> {
                    CircularProgressIndicator(
                        Modifier.size(AppCardDefaults.SpinnerSize),
                        strokeWidth = AppCardDefaults.SpinnerStroke,
                    )
                }
                errorMessage != null -> {
                    Text(
                        stringResource(R.string.card_failed, errorMessage),
                        color = AppTheme.colors.error,
                    )
                }
                else -> {
                    content()
                }
            }
        }
    }
}

/** Default sizes for [AppCard]. */
object AppCardDefaults {
    /** Hairline outline around the card. */
    val BorderWidth = 1.dp

    /** Spinner shown while the content loads. */
    val SpinnerSize = 24.dp

    /** Line width of the spinner. */
    val SpinnerStroke = 2.dp
}

@ThemePreviews
@Composable
private fun AppCardPreview() {
    WandertTheme { AppCard { Text("Kahlenberg loop") } }
}

@ThemePreviews
@Composable
private fun AppCardLoadingPreview() {
    WandertTheme { AppCard(loading = true) {} }
}

@ThemePreviews
@Composable
private fun AppCardErrorPreview() {
    WandertTheme { AppCard(errorMessage = "Component not found") {} }
}
