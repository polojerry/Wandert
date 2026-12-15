package com.wandert.core.designsystem.icon

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.wandert.core.designsystem.R

/** The app's own icons. Screens use these instead of loading drawables themselves. */
object AppIcons {
    /** Submits the text the user typed, or leads onward. */
    val Send: Painter
        @Composable get() = painterResource(R.drawable.ic_send)

    /** Marks something as finished, such as a completed hike. */
    val Check: Painter
        @Composable get() = painterResource(R.drawable.ic_check)
}
