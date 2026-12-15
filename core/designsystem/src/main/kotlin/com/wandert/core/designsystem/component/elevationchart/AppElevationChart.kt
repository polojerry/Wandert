package com.wandert.core.designsystem.component.elevationchart

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wandert.core.designsystem.R
import com.wandert.core.designsystem.component.card.TaggedCard
import com.wandert.core.designsystem.component.trailprogress.km
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Height profile of a route, with the hiker's position marked on it. For distances and arrival
 * time use [com.wandert.core.designsystem.component.trailprogress.AppTrailProgress].
 *
 * @param tag Name shown on the top border, usually the catalog component's name.
 * @param points Elevations in metres, sampled evenly along the route.
 * Fewer than two draw only the grid.
 * @param positionIndex Index into [points] where the hiker is. Null or out of range hides
 * the marker.
 * @param km Length of the route in kilometres, shown under the chart's end. Null hides both ends.
 * @param caption Short caption, usually the route name. Read to screen readers only, as the
 * surface around the chart already shows it.
 * @param modifier Modifier applied to the card.
 */
@Composable
fun AppElevationChart(
    tag: String,
    points: List<Float>,
    positionIndex: Int?,
    km: Float?,
    caption: String,
    modifier: Modifier = Modifier,
) {
    val index = positionIndex?.takeIf { it in points.indices }
    val line = AppTheme.colors.secondary
    val fill = AppTheme.extendedColors.chartFill
    val grid = AppTheme.colors.outlineVariant
    val marker = AppTheme.colors.primary
    // Numbers go in as strings, so they look the same in every locale.
    val here = index?.let {
        stringResource(
            R.string.elevation_chart_height,
            points[it].toInt().toString(),
        )
    }
    val description = if (index == null || here == null) {
        stringResource(R.string.elevation_chart_description, caption)
    } else {
        stringResource(
            R.string.elevation_chart_description_marker,
            caption,
            (index + 1).toString(),
            points.size.toString(),
            here,
        )
    }

    TaggedCard(tag, modifier) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(AppElevationChartDefaults.ChartHeight)
                .semantics { contentDescription = description },
        ) {
            drawProfile(points, index, line, fill, grid, marker)
        }
        // Start, height at the marker, end: as in the design's live hike.
        if (km != null || here != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val style = AppTheme.dataTypography.wire
                val color = AppTheme.colors.onSurfaceVariant
                val start = km?.let { stringResource(R.string.elevation_chart_km, "0") }
                val end = km?.let { stringResource(R.string.elevation_chart_km, it.km().removeSuffix(".0")) }
                Text(start.orEmpty(), style = style, color = color)
                Text(here.orEmpty(), style = style, color = color)
                Text(end.orEmpty(), style = style, color = color)
            }
        }
    }
}

/** Default sizes for [AppElevationChart]. */
object AppElevationChartDefaults {
    /** Height of the drawing area. */
    val ChartHeight = 112.dp

    /** Thickness of the horizontal grid lines. */
    val GridStroke = 1.dp

    /** Thickness of the elevation line and the marker's ring. */
    val LineStroke = 2.dp

    /** Radius of the position marker. */
    val MarkerRadius = 6.dp

    /** Radius of the ring around the position marker. */
    val MarkerRingRadius = 12.dp
}

private const val MARKER_RING_ALPHA = 0.4f

/** Horizontal bands of the grid; the lines sit between them. */
private const val GRID_BANDS = 4

/** The line's lowest point, as a share of the height from the top, and the share it spans. */
private const val LINE_BOTTOM = 0.85f
private const val LINE_SPAN = 0.7f

/** Grid, filled area, line and the marker at [index], if any. */
private fun DrawScope.drawProfile(
    points: List<Float>,
    index: Int?,
    line: Color,
    fill: Color,
    grid: Color,
    marker: Color,
) {
    for (i in 1 until GRID_BANDS) {
        drawLine(
            grid,
            Offset(0f, size.height * i / GRID_BANDS),
            Offset(size.width, size.height * i / GRID_BANDS),
            AppElevationChartDefaults.GridStroke.toPx(),
        )
    }
    if (points.size < 2) return
    val lo = points.min()
    val span = (points.max() - lo).coerceAtLeast(1f)

    fun at(i: Int) =
        Offset(
            size.width * i / points.lastIndex,
            size.height * (LINE_BOTTOM - LINE_SPAN * (points[i] - lo) / span),
        )

    val path = Path().apply {
        moveTo(at(0).x, at(0).y)
        for (i in 1..points.lastIndex) lineTo(at(i).x, at(i).y)
    }
    val area = Path().apply {
        addPath(path)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    val lineStroke = AppElevationChartDefaults.LineStroke.toPx()
    drawPath(area, fill)
    drawPath(path, line, style = Stroke(lineStroke, join = StrokeJoin.Round))
    index?.let {
        drawCircle(
            marker.copy(alpha = MARKER_RING_ALPHA),
            AppElevationChartDefaults.MarkerRingRadius.toPx(),
            at(it),
            style = Stroke(lineStroke),
        )
        drawCircle(marker, AppElevationChartDefaults.MarkerRadius.toPx(), at(it))
    }
}

@Suppress("MagicNumber") // sample elevations for the previews
private val previewPoints = listOf(190f, 260f, 360f, 440f, 370f, 240f, 200f)

@ThemePreviews
@Composable
private fun AppElevationChartPreview() {
    WandertTheme { AppElevationChart("ElevationProfile", previewPoints, 2, 7f, "Kahlenberg loop") }
}

@ThemePreviews
@Composable
private fun AppElevationChartNoMarkerPreview() {
    WandertTheme { AppElevationChart("ElevationProfile", previewPoints, null, null, "Kahlenberg loop") }
}

@ThemePreviews
@Composable
private fun AppElevationChartEmptyPreview() {
    WandertTheme { AppElevationChart("ElevationProfile", emptyList(), null, null, "") }
}
