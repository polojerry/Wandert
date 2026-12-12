package com.wandert.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every Topo background and its "on" colour meet WCAG AA for body text (4.5:1), in Day and in Night. */
class ContrastTest {
    @Test
    fun `day pairs are readable`() =
        assertReadable(TopoDay)

    @Test
    fun `night pairs are readable`() =
        assertReadable(TopoNight)

    private fun assertReadable(scheme: ColorScheme) =
        with(scheme) {
            mapOf(
                "primary" to (primary to onPrimary),
                "primaryContainer" to (primaryContainer to onPrimaryContainer),
                "secondary" to (secondary to onSecondary),
                "secondaryContainer" to (secondaryContainer to onSecondaryContainer),
                "surface" to (surface to onSurface),
                "surface/variant" to (surface to onSurfaceVariant),
                "surfaceContainer/variant" to (surfaceContainer to onSurfaceVariant),
                "error" to (error to onError),
                "errorContainer" to (errorContainer to onErrorContainer),
            ).forEach { (name, pair) ->
                val ratio = contrast(pair.first, pair.second)
                assertTrue("$name contrast is $ratio", ratio >= 4.5)
            }
        }

    private fun contrast(a: Color, b: Color): Float {
        val (la, lb) = a.luminance() to b.luminance()
        return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
    }
}
