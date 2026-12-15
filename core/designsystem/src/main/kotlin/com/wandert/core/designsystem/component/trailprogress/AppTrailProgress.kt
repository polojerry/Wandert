package com.wandert.core.designsystem.component.trailprogress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wandert.core.designsystem.R
import com.wandert.core.designsystem.component.card.TaggedCard
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Live progress of the hike under way: a bar, kilometres done and left, arrival time and the next
 * junction. Missing values show as a dash. For the height profile use
 * [com.wandert.core.designsystem.component.elevationchart.AppElevationChart].
 *
 * @param tag Name shown on the top border, usually the catalog component's name.
 * @param kmDone Kilometres walked so far.
 * @param kmLeft Kilometres left to the end of the route.
 * @param eta Arrival time, already formatted.
 * @param nextJunction Name of the next junction or landmark.
 */
@Composable
fun AppTrailProgress(
    tag: String,
    kmDone: Float?,
    kmLeft: Float?,
    eta: String?,
    nextJunction: String?,
    modifier: Modifier = Modifier,
) {
    TaggedCard(tag, modifier) {
        LinearProgressIndicator(
            progress = { trailFraction(kmDone, kmLeft) },
            modifier = Modifier
                .fillMaxWidth()
                .height(AppTrailProgressDefaults.BarHeight),
            color = AppTheme.colors.primary,
            trackColor = AppTheme.colors.outlineVariant,
            gapSize = AppTrailProgressDefaults.BarGap,
            drawStopIndicator = {},
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.space200),
        ) {
            Stat(
                stringResource(R.string.trail_progress_km_done),
                kmDone?.km(),
                Modifier.weight(1f),
            )
            Stat(
                stringResource(R.string.trail_progress_km_left),
                kmLeft?.km(),
                Modifier.weight(1f),
            )
            Stat(stringResource(R.string.trail_progress_eta), eta, Modifier.weight(1f))
        }
        Text("→ ${nextJunction ?: MISSING}", style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurface)
    }
}

/** Default sizes for [AppTrailProgress]. */
object AppTrailProgressDefaults {
    /** Thickness of the progress bar. */
    val BarHeight = 8.dp

    /** Gap between the walked and the remaining part of the bar. */
    val BarGap = 0.dp
}

private const val MISSING = "–"

/** Share of the route walked, from 0 to 1; a null distance counts as 0. */
internal fun trailFraction(kmDone: Float?, kmLeft: Float?): Float {
    val total = (kmDone ?: 0f) + (kmLeft ?: 0f)
    return if (total > 0f) (kmDone ?: 0f) / total else 0f
}

private const val TENTHS = 10

/** One decimal with a dot in every locale, without a JVM Locale (not on KMP). */
internal fun Float.km(): String {
    val tenths = (this * TENTHS).roundToInt()
    return "${if (tenths < 0) "-" else ""}${abs(tenths) / TENTHS}.${abs(tenths) % TENTHS}"
}

@Composable
private fun Stat(
    label: String,
    value: String?,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.space100)) {
        Text(
            label,
            style = AppTheme.dataTypography.dataLabel,
            color = AppTheme.colors.onSurfaceVariant,
        )
        Text(value ?: MISSING, style = AppTheme.dataTypography.dataLarge, color = AppTheme.colors.onSurface)
    }
}

@ThemePreviews
@Composable
private fun AppTrailProgressPreview() {
    WandertTheme {
        AppTrailProgress(
            tag = "TrailProgress",
            kmDone = 2.9f,
            kmLeft = 4.1f,
            eta = "11:42",
            nextJunction = "Josefinenhütte",
        )
    }
}

@ThemePreviews
@Composable
private fun AppTrailProgressFinishedPreview() {
    WandertTheme {
        AppTrailProgress(
            tag = "TrailProgress",
            kmDone = 7f,
            kmLeft = 0f,
            eta = "11:42",
            nextJunction = "Josefinenhütte",
        )
    }
}

@ThemePreviews
@Composable
private fun AppTrailProgressEmptyPreview() {
    WandertTheme { AppTrailProgress("TrailProgress", null, null, null, null) }
}
