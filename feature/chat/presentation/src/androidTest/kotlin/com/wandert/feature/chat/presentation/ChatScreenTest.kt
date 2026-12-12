package com.wandert.feature.chat.presentation

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wandert.core.designsystem.theme.WandertTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** The chat screen on its own: fake state in, the actions it sends out. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ChatScreenTest {
    private val actions = mutableListOf<ChatAction>()

    private fun ComposeUiTest.show(state: ChatState = ChatState(suggestions = listOf(SUGGESTION))) =
        setContent {
            WandertTheme {
                ChatScreen(state = state, onAction = { actions += it })
            }
        }

    @Test
    fun suggestionChip_sendsItsText() =
        runComposeUiTest {
            show()
            onNodeWithText(SUGGESTION).performClick()
            assertEquals(listOf(ChatAction.OnSend(SUGGESTION)), actions)
        }

    @Test
    fun userMessage_showsAsABubble() =
        runComposeUiTest {
            show(ChatState(items = listOf(ChatItem.User("1", "Easy hike, please"))))
            onNodeWithText("Easy hike, please").assertIsDisplayed()
        }

    private companion object {
        const val SUGGESTION = "Easy 2-hour hike"
    }
}
