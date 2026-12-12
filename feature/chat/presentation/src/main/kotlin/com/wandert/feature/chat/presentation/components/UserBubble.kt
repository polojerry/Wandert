package com.wandert.feature.chat.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

private const val MAX_WIDTH_FRACTION = 0.8f

/** What the user said, right-aligned with a small tail corner. */
@Composable
internal fun UserBubble(text: String, modifier: Modifier = Modifier) {
    // A speech bubble's tail corner has no Material shape, so it borrows the smallest radius.
    val shape = AppTheme.shapes.large.copy(bottomEnd = AppTheme.shapes.extraSmall.bottomEnd)
    // Outer box caps the bubble at 80% of the row; the Text inside hugs short messages.
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Box(Modifier.fillMaxWidth(MAX_WIDTH_FRACTION), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = text,
                style = AppTheme.typography.bodyLarge,
                modifier = Modifier
                    .background(AppTheme.colors.surfaceContainerHigh, shape)
                    .padding(
                        horizontal = AppTheme.spacing.space400,
                        vertical = AppTheme.spacing.space300,
                    ),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun UserBubblePreview() {
    WandertTheme { UserBubble("Easy 2-hour hike, U-Bahn, dog-friendly") }
}

@ThemePreviews
@Composable
private fun UserBubbleLongPreview() {
    WandertTheme {
        UserBubble(
            text =
                "Is there an easy two-hour hike near the U-Bahn where I can take my dog along?",
        )
    }
}
