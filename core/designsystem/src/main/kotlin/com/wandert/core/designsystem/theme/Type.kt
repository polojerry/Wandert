package com.wandert.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.wandert.core.designsystem.R

@OptIn(ExperimentalTextApi::class)
private fun variable(res: Int, vararg weights: Int) =
    FontFamily(
        weights.map { w ->
            Font(
                resId = res,
                weight = FontWeight(w),
                variationSettings = FontVariation.Settings(FontVariation.weight(w)),
            )
        },
    )

internal val SpaceGrotesk = variable(R.font.space_grotesk, 400, 500, 700)
internal val JetBrainsMono = variable(R.font.jetbrains_mono, 400, 500)

private fun style(
    family: FontFamily,
    size: Int,
    line: Int,
    weight: Int,
) =
    TextStyle(fontFamily = family, fontWeight = FontWeight(weight), fontSize = size.sp, lineHeight = line.sp)

private fun display(
    size: Int,
    line: Int,
    weight: Int,
) =
    style(SpaceGrotesk, size, line, weight)

private fun mono(
    size: Int,
    line: Int,
    weight: Int,
) =
    style(JetBrainsMono, size, line, weight)

// Topo doesn't define display, headlineLarge/Medium, bodySmall or labelMedium/Small: those keep the M3 baseline.
internal val Typography = Typography(
    displayLarge = display(57, 64, 400),
    displayMedium = display(45, 52, 400),
    displaySmall = display(36, 44, 400),
    headlineLarge = display(32, 40, 400),
    headlineMedium = display(28, 36, 400),
    headlineSmall = display(24, 30, 500),
    titleLarge = display(22, 28, 700).copy(letterSpacing = (-0.01).em),
    titleMedium = display(19, 24, 500),
    titleSmall = display(17, 22, 500),
    bodyLarge = display(15, 21, 400),
    bodyMedium = display(14, 20, 400),
    bodySmall = display(12, 16, 400),
    labelLarge = display(14, 20, 700),
    labelMedium = display(12, 16, 500),
    labelSmall = display(11, 16, 500),
)

/** Topo "Data" styles (JetBrains Mono): fixed-width digits so live numbers don't jitter. */
object TopoType {
    /** TrailProgress numbers. */
    val dataLarge = mono(22, 26, 500)

    /** Stat values on cards, chips, input text. */
    val dataMedium = mono(13, 18, 400)

    /** Upper-case stat labels; always onSurfaceVariant. */
    val dataLabel = mono(10, 14, 400).copy(letterSpacing = 0.04.em)

    /** Wire log lines and surface labels. */
    val wire = mono(11, 16, 400)
}
