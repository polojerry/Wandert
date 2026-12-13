package com.wandert.feature.chat.presentation.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.feature.chat.presentation.R

/** Says that the agent is working, until its reply starts to show. */
@Composable
internal fun ThinkingRow(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.thinking),
        style = AppTheme.dataTypography.dataMedium,
        color = AppTheme.colors.onSurfaceVariant,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
