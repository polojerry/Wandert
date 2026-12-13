package com.wandert.feature.chat.presentation

import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wandert.core.designsystem.theme.WandertTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** The chat screen on its own: fake state in, the actions it sends out. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ChatScreenTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val actions = mutableListOf<ChatAction>()

    private fun ComposeUiTest.show(state: ChatState = ChatState(suggestions = listOf(SUGGESTION))) =
        setContent {
            WandertTheme {
                ChatScreen(state = state, onAction = { actions += it })
            }
        }

    @Test
    fun emptyChat_showsTheInvitation() =
        runComposeUiTest {
            show()
            onNodeWithText(context.getString(R.string.empty_title)).assertIsDisplayed()
        }

    @Test
    fun emptyChat_scrollsToItsTextWhenShort() =
        runComposeUiTest {
            // As short as a phone in landscape: the picture alone is taller than the room it gets.
            setContent {
                WandertTheme { ChatScreen(state = ChatState(), onAction = {}, modifier = Modifier.height(360.dp)) }
            }
            onNodeWithText(context.getString(R.string.empty_body)).performScrollTo().assertIsDisplayed()
        }

    @Test
    fun suggestionChip_sendsItsText() =
        runComposeUiTest {
            show()
            onNodeWithText(SUGGESTION).performClick()
            assertEquals(listOf(ChatAction.OnSend(SUGGESTION)), actions)
        }

    @Test
    fun send_sendsTheDraftAndEmptiesTheField() =
        runComposeUiTest {
            show()
            onNode(hasSetTextAction()).performTextInput("Kahlenberg")
            onNodeWithContentDescription(context.getString(R.string.send)).performClick()

            assertEquals(listOf(ChatAction.OnSend("Kahlenberg")), actions)
            onNode(hasSetTextAction() and hasText("Kahlenberg")).assertDoesNotExist()
        }

    @Test
    fun userMessage_showsAsABubble() =
        runComposeUiTest {
            show(ChatState(items = listOf(ChatItem.User("1", "Easy hike, please"))))
            onNodeWithText("Easy hike, please").assertIsDisplayed()
            onNodeWithText(context.getString(R.string.empty_title)).assertDoesNotExist()
        }

    @Test
    fun thinking_showsTheThinkingRow() =
        runComposeUiTest {
            show(ChatState(items = listOf(ChatItem.User("1", "Easy hike")), isThinking = true))
            onNodeWithText(context.getString(R.string.thinking)).assertIsDisplayed()
        }

    @Test
    fun agentReply_showsItsTextAndTheFallback() =
        runComposeUiTest {
            show(ChatState(items = listOf(ChatItem.AgentText("1", "Try Kahlenberg."), ChatItem.Unavailable("2"))))
            onNodeWithText("Try Kahlenberg.").assertIsDisplayed()
            onNodeWithText(context.getString(R.string.agent_unavailable)).assertIsDisplayed()
        }

    private companion object {
        const val SUGGESTION = "Easy 2-hour hike"
    }
}
