package com.wandert.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val Orange10 = Color(0xFF331300)
internal val Orange12 = Color(0xFF3A1600)
internal val Orange31 = Color(0xFF7A3510)
internal val Orange47 = Color(0xFFB8501A)
internal val Orange73 = Color(0xFFFF9A57)
internal val Orange90 = Color(0xFFFFDCC7)

internal val Teal20 = Color(0xFF00382B)
internal val Teal29 = Color(0xFF1F4D40)
internal val Teal45 = Color(0xFF17775F)
internal val Teal78 = Color(0xFF7FD1B9)
internal val Teal91 = Color(0xFFCDEDE3)
internal val Teal93 = Color(0xFFE2EFEA)

internal val Red10 = Color(0xFF410002)
internal val Red20 = Color(0xFF690005)
internal val Red30 = Color(0xFF93000A)
internal val Red40 = Color(0xFFBA1A1A)
internal val Red80 = Color(0xFFFFB4AB)
internal val Red90 = Color(0xFFFFDAD6)

internal val Neutral4 = Color(0xFF0B100E)
internal val Neutral6 = Color(0xFF0F1513)
internal val Neutral9 = Color(0xFF131B18)
internal val Neutral10 = Color(0xFF151D1A)
internal val Neutral11 = Color(0xFF14201B)
internal val Neutral15 = Color(0xFF1C2925)
internal val Neutral16 = Color(0xFF1E2A26)
internal val Neutral19 = Color(0xFF233029)
internal val Neutral23 = Color(0xFF2C3A35)
internal val Neutral30 = Color(0xFF3A4A44)
internal val Neutral42 = Color(0xFF56675F)
internal val Neutral51 = Color(0xFF6B7D75)
internal val Neutral56 = Color(0xFF7A8A83)
internal val Neutral65 = Color(0xFF8FA39A)
internal val Neutral73 = Color(0xFFA9B8B1)
internal val Neutral84 = Color(0xFFC9D4CF)
internal val Neutral91 = Color(0xFFE1E8E4)
internal val Neutral92 = Color(0xFFE3EAE6)
internal val Neutral93 = Color(0xFFE6EEE9)
internal val Neutral95 = Color(0xFFEEF3F0)
internal val Neutral97 = Color(0xFFF5F7F4)

internal val White = Color(0xFFFFFFFF)

internal val TopoDay = lightColorScheme(
    primary = Orange47,
    onPrimary = White,
    primaryContainer = Orange90,
    onPrimaryContainer = Orange12,
    secondary = Teal45,
    onSecondary = White,
    secondaryContainer = Teal91,
    onSecondaryContainer = Teal20,
    background = Neutral97,
    onBackground = Neutral11,
    surface = Neutral97,
    onSurface = Neutral11,
    onSurfaceVariant = Neutral42,
    surfaceContainerLowest = White,
    surfaceContainerLow = Neutral95,
    surfaceContainer = White,
    surfaceContainerHigh = Neutral92,
    outline = Neutral56,
    outlineVariant = Neutral84,
    error = Red40,
    onError = White,
    errorContainer = Red90,
    onErrorContainer = Red10,
)

internal val TopoNight = darkColorScheme(
    primary = Orange73,
    onPrimary = Orange10,
    primaryContainer = Orange31,
    onPrimaryContainer = Orange90,
    secondary = Teal78,
    onSecondary = Teal20,
    secondaryContainer = Teal29,
    onSecondaryContainer = Teal91,
    background = Neutral6,
    onBackground = Neutral93,
    surface = Neutral6,
    onSurface = Neutral93,
    onSurfaceVariant = Neutral65,
    surfaceContainerLowest = Neutral4,
    surfaceContainerLow = Neutral9,
    surfaceContainer = Neutral10,
    surfaceContainerHigh = Neutral19,
    outline = Neutral51,
    outlineVariant = Neutral23,
    error = Red80,
    onError = Red20,
    errorContainer = Red30,
    onErrorContainer = Red90,
)

/** Topo color roles with no Material 3 slot. None sits behind text, so none has an "on" pair. */
@Immutable
data class TopoColors(
    /** Decorative contour lines behind the header; never behind text. */
    val contour: Color,
    /** 1px dashed outline marking "rendered from agent JSON". */
    val frame: Color,
    /** ElevationProfile area under the line. */
    val chartFill: Color,
)

internal val TopoDayExtras = TopoColors(Neutral91, Neutral73, Teal93)

internal val TopoNightExtras = TopoColors(Neutral16, Neutral30, Neutral15)

internal val LocalTopoColors = staticCompositionLocalOf<TopoColors> {
    error("TopoColors not provided. Wrap content in WandertTheme.")
}
