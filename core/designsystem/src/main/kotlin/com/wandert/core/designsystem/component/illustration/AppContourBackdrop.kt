// Coordinates and stroke are copied from the design's SVG; naming them says nothing.
@file:Suppress("MagicNumber")

package com.wandert.core.designsystem.component.illustration

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * The faint contour lines across the top of every Topo screen, behind the app bar. Decoration
 * only: hidden from screen readers. Place it full width at the top, under a transparent app bar.
 * It keeps the design's 390:160 shape, so its height follows its width.
 *
 * @param modifier Modifier applied to the canvas.
 */
@Composable
fun AppContourBackdrop(modifier: Modifier = Modifier) {
    val lines = remember { LINES.map(::svgPath) }
    val color = AppTheme.extendedColors.contour
    Canvas(modifier.aspectRatio(VIEW_W / VIEW_H)) {
        scale(size.width / VIEW_W, pivot = Offset.Zero) {
            lines.forEach { drawPath(it, color, style = Stroke(1.2f)) }
        }
    }
}

private const val VIEW_W = 390f
private const val VIEW_H = 160f

private val LINES = listOf(
    "M-20 52 C60 16 120 84 200 44 S330 8 410 44",
    "M-20 80 C60 44 130 112 210 72 S330 36 410 72",
    "M-20 108 C70 72 140 140 220 100 S340 64 410 100",
    "M-20 136 C70 100 150 168 230 128 S340 92 410 128",
)

@ThemePreviews
@Composable
private fun AppContourBackdropPreview() {
    WandertTheme { Surface { AppContourBackdrop(Modifier.fillMaxWidth()) } }
}
