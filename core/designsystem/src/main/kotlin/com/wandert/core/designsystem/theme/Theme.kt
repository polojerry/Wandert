package com.wandert.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp

/**
 * Topo corner radii by Material size: extraSmall for tags and progress bars, small for chips and the wire log well,
 * medium for buttons and inputs, large for cards and custom components, extraLarge for the A2UI surface frame and
 * bottom-sheet top corners.
 */
private val TopoShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

/**
 * Root Topo theme. Wrap every screen and preview in it so Material components and [AppTheme] tokens resolve to
 * Topo colors, typography, shapes and spacing. No dynamic color: the brand look is part of the demo.
 *
 * @param darkTheme Whether to use the Night scheme. Follows the system setting by default.
 */
@Composable
fun WandertTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val spacing = Spacing()
    CompositionLocalProvider(
        LocalTopoColors provides if (darkTheme) TopoNightExtras else TopoDayExtras,
        LocalSpacing provides spacing,
        LocalSemanticSpacing provides semanticSpacing(spacing),
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) TopoNight else TopoDay,
            typography = Typography,
            shapes = TopoShapes,
            content = content,
        )
    }
}

/** Single entry point for all design tokens inside composables. Only valid inside [WandertTheme]. */
object AppTheme {
    /** Material color roles (primary, surface, outline and so on). */
    val colors: ColorScheme
        @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme

    /** Topo color roles that Material has no slot for, such as the chart fill and the surface frame. */
    val extendedColors: TopoColors
        @Composable @ReadOnlyComposable get() = LocalTopoColors.current

    /** The 15 Material text roles in Space Grotesk. */
    val typography: Typography
        @Composable @ReadOnlyComposable get() = MaterialTheme.typography

    /** Monospaced Topo data styles for live numbers, stat labels and wire log lines. */
    val dataTypography: TopoType
        @Composable @ReadOnlyComposable get() = TopoType

    /** The five Material corner sizes. */
    val shapes: Shapes
        @Composable @ReadOnlyComposable get() = MaterialTheme.shapes

    /** Raw 4dp spacing scale. Prefer [semanticSpacing]. */
    val spacing: Spacing
        @Composable @ReadOnlyComposable get() = LocalSpacing.current

    /** Spacing by role. The default for padding, margins and gaps. */
    val semanticSpacing: SemanticSpacing
        @Composable @ReadOnlyComposable get() = LocalSemanticSpacing.current
}
