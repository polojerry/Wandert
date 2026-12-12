// Coordinates and paths are copied from the design's SVG; naming or wrapping them says nothing.
@file:Suppress("MagicNumber", "MaxLineLength")

package com.wandert.core.designsystem.component.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * A contour map with a dashed trail climbing to a summit. The picture for an empty
 * screen that invites the user to plan a hike. It keeps the 300:220 shape of the design, so give
 * it a width or a height, not both.
 *
 * @param contentDescription What the picture shows, for screen readers.
 */
@Composable
fun AppTrailIllustration(contentDescription: String, modifier: Modifier = Modifier) {
    val faint = remember { FAINT.map(::svgPath) }
    val rings = remember { RINGS.map(::svgPath) }
    val trail = remember { svgPath(TRAIL) }
    val contour = AppTheme.extendedColors.contour
    val ring = AppTheme.colors.secondary
    val accent = AppTheme.colors.primary
    val ground = AppTheme.colors.surface
    val ink = AppTheme.colors.onSurface
    Canvas(
        modifier
            .aspectRatio(VIEW_W / VIEW_H)
            .semantics { this.contentDescription = contentDescription },
    ) {
        // Drawn in the design's 300x220 units, so strokes and dashes scale with the picture.
        scale(size.width / VIEW_W, size.height / VIEW_H, pivot = Offset.Zero) {
            faint.forEach { drawPath(it, contour, style = Stroke(1.5f)) }
            rings.forEachIndexed { i, path ->
                drawPath(path, ring, RING_ALPHA[i], Stroke(2.5f, join = StrokeJoin.Round))
            }
            drawPath(
                trail,
                accent,
                style = Stroke(
                    width = 2.5f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 7f)),
                ),
            )
            val start = Offset(30f, 210f)
            drawCircle(ground, 5f, start)
            drawCircle(ink, 5f, start, style = Stroke(2f))
            val summit = Offset(152f, 138f)
            drawCircle(accent, 16f, summit, alpha = 0.35f, style = Stroke(2f))
            drawCircle(accent, 7f, summit)
        }
    }
}

/** Default sizes for [AppTrailIllustration]. */
object AppTrailIllustrationDefaults {
    /** Width of the picture in the design; text under it lines up to the same width. */
    val Width = 300.dp
}

/** An SVG path string (`d`) as a Compose path, in the SVG's own units. */
internal fun svgPath(d: String) =
    PathParser().parsePathString(d).toPath()

private const val VIEW_W = 300f
private const val VIEW_H = 220f

private val FAINT = listOf(
    "M-10 40 C60 10 110 60 180 30 S280 10 310 30",
    "M-10 196 C70 170 130 214 200 190 S280 172 310 186",
)

// Outermost ring first; each one higher up is drawn stronger.
@Suppress("ktlint:standard:max-line-length") // SVG path data from the design, one path per line
private val RINGS = listOf(
    "M28 170 C34 110 80 54 152 50 C222 46 266 104 272 158 C274 178 258 186 236 182 C200 176 150 186 104 190 C66 194 26 192 28 170 Z",
    "M60 162 C66 118 100 82 152 80 C204 78 236 118 240 154 C241 166 230 170 214 168 C188 164 150 170 116 172 C86 174 58 174 60 162 Z",
    "M92 154 C98 126 120 106 152 105 C184 104 204 128 207 150 C208 158 200 160 190 159 C174 157 150 160 128 161 C108 162 90 162 92 154 Z",
    "M124 146 C128 132 138 124 152 124 C166 124 176 134 177 145 C177 149 172 150 166 149 C160 148 150 150 140 150 C130 151 123 151 124 146 Z",
)
private val RING_ALPHA = floatArrayOf(0.35f, 0.55f, 0.8f, 1f)

private const val TRAIL = "M30 210 C70 204 64 182 98 176 C130 170 118 152 140 146"

@ThemePreviews
@Composable
private fun AppTrailIllustrationPreview() {
    WandertTheme {
        Surface { AppTrailIllustration("Trail to a summit", Modifier.width(AppTrailIllustrationDefaults.Width)) }
    }
}
