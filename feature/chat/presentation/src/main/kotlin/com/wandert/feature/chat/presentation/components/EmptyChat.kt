package com.wandert.feature.chat.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.wandert.core.designsystem.component.illustration.AppTrailIllustration
import com.wandert.core.designsystem.component.illustration.AppTrailIllustrationDefaults
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews
import com.wandert.feature.chat.presentation.R

/**
 * The chat before the first message: a trail picture and an invitation to ask. Centred when it
 * fits, and scrolls when it doesn't, as in landscape or with a large font.
 */
@Composable
internal fun EmptyChat(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                // At least the full height, so a short invitation stays centred.
                .heightIn(min = maxHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = AppTheme.spacing.space600,
                alignment = Alignment.CenterVertically,
            ),
        ) {
            AppTrailIllustration(
                contentDescription = stringResource(R.string.empty_illustration),
                modifier = Modifier.width(AppTrailIllustrationDefaults.Width),
            )
            Column(
                modifier = Modifier.widthIn(max = AppTrailIllustrationDefaults.Width),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.space200),
            ) {
                Text(
                    text = stringResource(R.string.empty_title),
                    // The design sets this headline bold and tight, like the wordmark; the token is medium.
                    style = AppTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = AppTheme.typography.titleLarge.letterSpacing,
                    ),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.empty_body),
                    style = AppTheme.typography.bodyLarge,
                    color = AppTheme.colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@ThemePreviews
@Composable
private fun EmptyChatPreview() {
    WandertTheme { Surface { EmptyChat() } }
}
