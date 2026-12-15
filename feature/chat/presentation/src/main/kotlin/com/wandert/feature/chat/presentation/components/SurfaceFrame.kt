package com.wandert.feature.chat.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews
import com.wandert.feature.chat.domain.HIKE_SURFACE_ID
import com.wandert.feature.chat.domain.REPLY_SURFACE_PREFIX
import com.wandert.feature.chat.presentation.R

private val DashLength = 4.dp
private val DashGap = 3.dp
private val DashStroke = 1.dp

/**
 * Dashed frame marking "rendered from agent JSON", with the surface label, and "AI-generated" when the model wrote
 * it (the app's own "unavailable" surface isn't), or "simulated walk" on the app's hike surface.
 *
 * @param surfaceId The surface inside, shown as its label and used to pick the note.
 * @param content The rendered surface.
 */
@Composable
internal fun SurfaceFrame(
    surfaceId: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = AppTheme.shapes.extraLarge
    val frame = AppTheme.extendedColors.frame
    Column(
        modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surfaceContainerLow, shape)
            .drawBehind {
                val dash = PathEffect
                    .dashPathEffect(floatArrayOf(DashLength.toPx(), DashGap.toPx()))
                drawOutline(
                    shape.createOutline(size, layoutDirection, this),
                    frame,
                    style = Stroke(DashStroke.toPx(), pathEffect = dash),
                )
            }.padding(AppTheme.spacing.space400),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.space300),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val label = AppTheme.dataTypography.wire
            val color = AppTheme.colors.onSurfaceVariant
            Text(
                text = stringResource(R.string.surface_label, surfaceId),
                style = label,
                color = color,
            )
            val origin = when {
                surfaceId == HIKE_SURFACE_ID -> R.string.simulated_walk
                surfaceId.startsWith(REPLY_SURFACE_PREFIX) -> R.string.ai_generated
                else -> null
            }
            if (origin != null) Text(stringResource(origin), style = label, color = color)
        }
        content()
    }
}

@ThemePreviews
@Composable
private fun SurfaceFrameReplyPreview() {
    WandertTheme { SurfaceFrame("reply1") { Text("Agent content") } }
}

@ThemePreviews
@Composable
private fun SurfaceFrameUnavailablePreview() {
    WandertTheme { SurfaceFrame("unavailable1") { Text("Agent unavailable.") } }
}

@ThemePreviews
@Composable
private fun SurfaceFrameHikePreview() {
    WandertTheme { SurfaceFrame(HIKE_SURFACE_ID) { Text("Walk content") } }
}
