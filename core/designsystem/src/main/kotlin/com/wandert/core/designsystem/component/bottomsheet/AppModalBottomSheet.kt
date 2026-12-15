package com.wandert.core.designsystem.component.bottomsheet

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews

/**
 * Sheet over the current screen for content the user looks at and dismisses. It always opens
 * fully, so the end of a long list isn't below the screen edge.
 *
 * @param onDismiss Called when the user swipes the sheet away or taps outside it.
 * @param modifier Modifier applied to the sheet.
 * @param content The sheet's content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppModalBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = AppTheme.colors.surfaceContainerLowest,
        content = content,
    )
}

@ThemePreviews
@Composable
private fun AppModalBottomSheetPreview() {
    WandertTheme { AppModalBottomSheet({}) { Text("Wire") } }
}
