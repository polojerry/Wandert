package com.wandert.core.designsystem.component.imageplaceholder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wandert.core.designsystem.R
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Fills the space of a photo that isn't there: a plain tile while it loads, with a short notice once it failed.
 *
 * @param failed Whether loading failed, as opposed to still running.
 * @param modifier Modifier applied to the tile.
 */
@Composable
fun AppImagePlaceholder(failed: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxSize()
            .background(AppTheme.colors.surfaceVariant),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (failed) {
            Text(
                stringResource(R.string.image_unavailable),
                style = AppTheme.typography.labelLarge,
                color = AppTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun AppImagePlaceholderLoadingPreview() {
    WandertTheme { AppImagePlaceholder(failed = false, Modifier.height(120.dp)) }
}

@ThemePreviews
@Composable
private fun AppImagePlaceholderFailedPreview() {
    WandertTheme { AppImagePlaceholder(failed = true, Modifier.height(120.dp)) }
}
