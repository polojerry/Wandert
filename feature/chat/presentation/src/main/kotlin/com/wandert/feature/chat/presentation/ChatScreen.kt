package com.wandert.feature.chat.presentation

import androidx.a2ui.model.processor.A2uiSurfaceModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wandert.core.designsystem.component.iconbutton.AppOutlinedIconButton
import com.wandert.core.designsystem.component.illustration.AppContourBackdrop
import com.wandert.core.designsystem.component.logo.AppLogo
import com.wandert.core.designsystem.component.segmentedbutton.AppSegmentedButtonRow
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews
import com.wandert.feature.chat.presentation.components.ChatItems
import com.wandert.feature.chat.presentation.components.EmptyChat
import com.wandert.feature.chat.presentation.components.InputBar
import com.wandert.feature.chat.presentation.components.WireSheet
import org.koin.androidx.compose.koinViewModel

/** Connects [ChatScreen] to its ViewModel, from Koin by default. */
@Composable
fun ChatRoot(viewModel: ChatViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val surfaces by viewModel.surfaces.collectAsStateWithLifecycle()
    val scripted by viewModel.scripted.collectAsStateWithLifecycle()
    ChatScreen(
        state = state,
        surfaces = surfaces,
        scripted = scripted,
        onAction = viewModel::onAction,
    )
}

/**
 * The one screen: app bar with the logo, the script | live switch and the wire button,
 * the chat column, then suggestion chips and the input row. The wire sheet opens over it.
 *
 * @param state Everything the chat shows.
 * @param surfaces The agent's surfaces alive right now, drawn in the agent rows.
 * @param scripted Whether the scripted agent answers, shown on the script | live switch.
 * @param onAction Called with what the user did.
 */
@Composable
fun ChatScreen(
    state: ChatState,
    surfaces: List<A2uiSurfaceModel>,
    scripted: Boolean,
    onAction: (ChatAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The draft only matters to the field, so it lives here and survives rotation, not in the ViewModel.
    var text by rememberSaveable { mutableStateOf("") }
    var showWire by rememberSaveable { mutableStateOf(false) }
    // The contour lines sit behind the app bar, so the bar and the scaffold are see-through.
    Box(modifier.fillMaxSize().background(AppTheme.colors.background)) {
        AppContourBackdrop(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars))
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = AppTheme.colors.onBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                ChatTopBar(
                    scripted = scripted,
                    onScriptedChange = { onAction(ChatAction.OnScriptedChange(it)) },
                    onShowWire = { showWire = true },
                )
            },
        ) { inner ->
            Column(
                modifier = Modifier
                    .padding(inner)
                    .fillMaxSize(),
            ) {
                val chatModifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                if (state.items.isEmpty() && !state.isThinking) {
                    EmptyChat(chatModifier)
                } else {
                    ChatItems(
                        items = state.items,
                        surfaces = surfaces,
                        isThinking = state.isThinking,
                        modifier = chatModifier,
                    )
                }
                InputBar(
                    suggestions = state.suggestions,
                    text = text,
                    onTextChange = { text = it },
                    onSend = {
                        onAction(ChatAction.OnSend(text))
                        text = ""
                    },
                    onSuggestionClick = { onAction(ChatAction.OnSend(it)) },
                )
            }
        }
    }
    if (showWire) WireSheet(state.wire, onDismiss = { showWire = false })
}

/** The logo, the script | live switch and the `{ }` wire button, over the contour lines. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatTopBar(
    scripted: Boolean,
    onScriptedChange: (Boolean) -> Unit,
    onShowWire: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = { AppLogo() },
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        actions = {
            AppSegmentedButtonRow(
                options = listOf(
                    stringResource(R.string.agent_script),
                    stringResource(R.string.agent_live),
                ),
                selectedIndex = if (scripted) 0 else 1,
                onSelect = { onScriptedChange(it == 0) },
                modifier = Modifier.padding(end = AppTheme.semanticSpacing.inlineGap),
            )
            AppOutlinedIconButton(
                onClick = onShowWire,
                label = "{ }",
                contentDescription = stringResource(R.string.show_wire),
                modifier = Modifier.padding(end = AppTheme.semanticSpacing.screenHorizontal),
            )
        },
    )
}

@ThemePreviews
@Composable
private fun ChatScreenEmptyPreview() {
    WandertTheme {
        ChatScreen(
            state = ChatState(suggestions = previewSuggestions),
            surfaces = emptyList(),
            scripted = false,
            onAction = {},
        )
    }
}

@ThemePreviews
@Composable
private fun ChatScreenPreview() {
    WandertTheme {
        ChatScreen(
            state = ChatState(
                items = listOf(
                    ChatItem.User("0", "Easy 2-hour hike, U-Bahn, dog-friendly"),
                ),
                suggestions = previewSuggestions,
            ),
            surfaces = emptyList(),
            scripted = false,
            onAction = {},
        )
    }
}

private val previewSuggestions = listOf(
    "Easy 2-hour hike, U-Bahn, dog-friendly",
    "Kahlenberg or Hermannskogel?",
)
