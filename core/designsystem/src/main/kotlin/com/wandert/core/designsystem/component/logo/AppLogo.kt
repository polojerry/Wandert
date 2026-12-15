package com.wandert.core.designsystem.component.logo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wandert.core.designsystem.R
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * The Wandert brand: the contour mark followed by the "wandert." wordmark with an orange dot.
 * Use it as the app bar title. It is the only place the brand appears, so screens never rebuild
 * it from an icon and a text.
 *
 * @param modifier Modifier applied to the row holding the mark and the wordmark.
 */
@Composable
fun AppLogo(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.semanticSpacing.iconTextGap),
    ) {
        // Two layers so each takes its colour from the theme; the wordmark already names the brand.
        Box(Modifier.size(AppLogoDefaults.MarkSize)) {
            Icon(
                painterResource(R.drawable.ic_logo_contours),
                null,
                Modifier.matchParentSize(),
                AppTheme.colors.secondary,
            )
            Icon(
                painterResource(R.drawable.ic_logo_dot),
                null,
                Modifier.matchParentSize(),
                AppTheme.colors.primary,
            )
        }
        Text(
            text = buildAnnotatedString {
                append("wandert")
                withStyle(SpanStyle(color = AppTheme.colors.primary)) { append(".") }
            },
            style = AppTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            // At a large system font the app bar runs out of room, so the wordmark shrinks to fit.
            autoSize = TextAutoSize.StepBased(
                minFontSize = AppLogoDefaults.MinWordmarkSize,
                maxFontSize = AppTheme.typography.headlineSmall.fontSize,
            ),
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Default sizes for [AppLogo]. */
object AppLogoDefaults {
    /** Edge length of the contour mark, sized to balance the outlined button in the app bar. */
    val MarkSize = 36.dp

    /** Smallest the wordmark gets when a large system font leaves it too little room. */
    val MinWordmarkSize = 4.sp
}

@ThemePreviews
@Composable
private fun AppLogoPreview() {
    WandertTheme { Surface { AppLogo() } }
}
