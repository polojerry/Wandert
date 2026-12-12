package com.wandert.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Raw spacing scale on a 4dp grid. Names are the percentage of the 4dp base.
 * Prefer [SemanticSpacing]; use these only when no semantic token fits.
 */
@Immutable
data class Spacing(
    /** No space. Use it to remove a default gap or padding explicitly. */
    val space0: Dp = 0.dp,
    /** Hairline offsets and optical alignment. Use sparingly. */
    val space050: Dp = 2.dp,
    /** Tight groupings, such as an icon next to its label or a stat label above its value. */
    val space100: Dp = 4.dp,
    /** Only for tight spacing inside dense components like chips and table cells. */
    val space150: Dp = 6.dp,
    /** Between closely related elements, such as chips or stat grid columns. */
    val space200: Dp = 8.dp,
    /** Inside compact components such as cards, and between related groups. */
    val space300: Dp = 12.dp,
    /** Standard padding and screen margins. */
    val space400: Dp = 16.dp,
    /** Between distinct groups and inside large containers like bottom sheets. */
    val space600: Dp = 24.dp,
    /** Between sections. */
    val space800: Dp = 32.dp,
    /** Large section breaks and empty states. */
    val space1200: Dp = 48.dp,
    /** Page-level separation. */
    val space1600: Dp = 64.dp,
)

/** Spacing by role. The default choice for padding, margins and gaps in screens and components. */
@Immutable
data class SemanticSpacing(
    /** Horizontal padding between the screen edge and its content. */
    val screenHorizontal: Dp,
    /** Vertical padding at the top and bottom of scrollable screen content. */
    val screenVertical: Dp,
    /** Gap between distinct sections of a screen, such as the sections of the wire sheet. */
    val sectionGap: Dp,
    /** Padding inside cards, between the card edge and its content. */
    val cardPadding: Dp,
    /** Gap between cards in a list or grid, such as trail cards inside one surface. */
    val cardGap: Dp,
    /** Padding inside list rows. */
    val listItemPadding: Dp,
    /** Padding inside dialogs and bottom sheets. */
    val dialogPadding: Dp,
    /** Vertical gap between related items stacked in a column, such as form fields. */
    val stackGap: Dp,
    /** Horizontal gap between items in a row, such as buttons or chips. */
    val inlineGap: Dp,
    /** Gap between an icon and its label. */
    val iconTextGap: Dp,
    /** Horizontal padding inside buttons. */
    val buttonPaddingHorizontal: Dp,
    /** Vertical padding inside buttons. */
    val buttonPaddingVertical: Dp,
    /** Padding inside chips and tags. */
    val chipPadding: Dp,
)

/** Maps each spacing role to a step of the raw scale [s]. */
internal fun semanticSpacing(s: Spacing) =
    SemanticSpacing(
        screenHorizontal = s.space400,
        screenVertical = s.space600,
        sectionGap = s.space800,
        cardPadding = s.space300,
        cardGap = s.space300,
        listItemPadding = s.space300,
        dialogPadding = s.space600,
        stackGap = s.space200,
        inlineGap = s.space200,
        iconTextGap = s.space100,
        // Topo asks for 20dp, which is off the scale. This uses 16dp until the scale gains a step for it.
        buttonPaddingHorizontal = s.space400,
        buttonPaddingVertical = s.space200,
        chipPadding = s.space200,
    )

internal val LocalSpacing = staticCompositionLocalOf { Spacing() }

internal val LocalSemanticSpacing = staticCompositionLocalOf { semanticSpacing(Spacing()) }
