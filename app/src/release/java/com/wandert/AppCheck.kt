package com.wandert

import android.content.Context

/** Release builds have no App Check provider: the talk runs the debug build. */
@Suppress("UNUSED_PARAMETER") // Same signature as the debug build's version.
internal fun installAppCheck(context: Context) =
    Unit
