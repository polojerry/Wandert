package com.wandert.feature.chat.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wandert.core.designsystem.component.logo.AppLogo
import com.wandert.core.designsystem.theme.AppTheme
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.core.designsystem.theme.preview.ThemePreviews
import com.wandert.feature.chat.presentation.components.ChatItems
import com.wandert.feature.chat.presentation.components.InputBar

/** Connects [ChatScreen] to its ViewModel. */
@Composable
fun ChatRoot(viewModel: ChatViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ChatScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

/**
 * The one screen: app bar with the logo, the chat column, then suggestion chips and the input row.
 *
 * @param state Everything the chat shows.
 * @param onAction Called with what the user did.
 */
@Composable
fun ChatScreen(
    state: ChatState,
    onAction: (ChatAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The draft only matters to the field, so it lives here and survives rotation, not in the ViewModel.
    var text by rememberSaveable { mutableStateOf("") }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AppTheme.colors.background,
        contentColor = AppTheme.colors.onBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { ChatTopBar() },
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize(),
        ) {
            ChatItems(
                items = state.items,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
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

/** The logo. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatTopBar(modifier: Modifier = Modifier) {
    TopAppBar(
        title = { AppLogo() },
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = AppTheme.colors.background),
    )
}

@ThemePreviews
@Composable
private fun ChatScreenEmptyPreview() {
    WandertTheme {
        ChatScreen(
            state = ChatState(suggestions = previewSuggestions),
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
            onAction = {},
        )
    }
}

private val previewSuggestions = listOf(
    "Easy 2-hour hike, U-Bahn, dog-friendly",
    "Kahlenberg or Hermannskogel?",
)
