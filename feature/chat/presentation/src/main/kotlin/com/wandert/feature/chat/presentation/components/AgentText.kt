package com.wandert.feature.chat.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wandert.core.designsystem.theme.AppTheme

/** The agent's plain-text reply: full width and left-aligned, without a bubble, like the agent's side of T1. */
@Composable
internal fun AgentText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = AppTheme.typography.bodyLarge,
        modifier = modifier.fillMaxWidth(),
    )
}
