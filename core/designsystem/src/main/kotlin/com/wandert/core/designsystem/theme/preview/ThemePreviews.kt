package com.wandert.core.designsystem.theme.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/** Renders a preview in Day and Night. Wrap the content in WandertTheme, which follows the preview's uiMode. */
@Preview(name = "Day")
@Preview(name = "Night", uiMode = Configuration.UI_MODE_NIGHT_YES)
annotation class ThemePreviews
