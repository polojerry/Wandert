package com.wandert.core.designsystem.component.hikesummary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wandert.core.designsystem.R
import com.wandert.core.designsystem.icon.AppIcons
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * "Hike done": a check on a tinted circle, the trail's name and what was walked, as a two-column grid
 * of stats on a tinted box. Blank stats are left out, and so is the box when all are blank. For the
 * hike under way use [com.wandert.core.designsystem.component.trailprogress.AppTrailProgress].
 *
 * @param name Name of the trail that was walked; left out when blank.
 * @param distance Distance walked, already formatted, for example "7.0 km".
 * @param time Time taken, already formatted, for example "2:04 h".
 * @param ascent Total ascent, already formatted, for example "+250 m".
 * @param highest Highest point reached, already formatted, for example "484 m".
 * @param modifier Modifier applied to the summary.
 */
@Composable
fun AppHikeSummary(
    name: String?,
    distance: String?,
    time: String?,
    ascent: String?,
    highest: String?,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    val stats = listOf(
        stringResource(R.string.hike_summary_distance) to distance,
        stringResource(R.string.hike_summary_time) to time,
        stringResource(R.string.hike_summary_ascent) to ascent,
        stringResource(R.string.hike_summary_highest) to highest,
    ).filterNot { it.second.isNullOrBlank() }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.space300)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.space300),
        ) {
            Box(
                Modifier
                    .size(AppHikeSummaryDefaults.BadgeSize)
                    .background(AppTheme.colors.secondaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(AppIcons.Check, contentDescription = null, tint = AppTheme.colors.onSecondaryContainer)
            }
            Column(verticalArrangement = Arrangement.spacedBy(spacing.space100)) {
                Text(
                    stringResource(R.string.hike_summary_title),
                    style = AppTheme.typography.titleMedium,
                    color = AppTheme.colors.onSurface,
                )
                if (!name.isNullOrBlank()) {
                    Text(name, style = AppTheme.typography.bodyMedium, color = AppTheme.colors.onSurfaceVariant)
                }
            }
        }
        if (stats.isNotEmpty()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.surfaceContainerHigh, AppTheme.shapes.medium)
                    .padding(spacing.space400),
                verticalArrangement = Arrangement.spacedBy(spacing.space400),
            ) {
                stats.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.space300)) {
                        row.forEach { (label, value) -> Stat(label, value.orEmpty(), Modifier.weight(1f)) }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** Default sizes for [AppHikeSummary]. */
object AppHikeSummaryDefaults {
    /** Diameter of the tinted circle behind the check mark. */
    val BadgeSize = 40.dp
}

@Composable
private fun Stat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.space100)) {
        Text(label, style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
        Text(
            value,
            style = AppTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
            color = AppTheme.colors.onSurface,
        )
    }
}

@ThemePreviews
@Composable
private fun AppHikeSummaryPreview() {
    WandertTheme {
        AppHikeSummary("Kahlenberg loop", "7.0 km", "2:04 h", "+250 m", "484 m")
    }
}

@ThemePreviews
@Composable
private fun AppHikeSummaryPartialPreview() {
    WandertTheme { AppHikeSummary("Kahlenberg loop", "7.0 km", null, "+250 m", "") }
}
