package com.wandert.feature.chat.presentation

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEqualTo
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wandert.core.designsystem.theme.WandertTheme
import com.wandert.feature.chat.presentation.components.EmptyChat
import com.wandert.feature.chat.presentation.wire.Wire
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The chat screen on its own: fake state in, the actions it sends out. Agent surfaces are the catalog test's job. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ChatScreenTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val actions = mutableListOf<ChatAction>()

    private fun ComposeUiTest.show(state: ChatState = ChatState(suggestions = listOf(SUGGESTION))) =
        setContent {
            WandertTheme {
                ChatScreen(state = state, surfaces = emptyList(), scripted = false, onAction = { actions += it })
            }
        }

    @Test
    fun emptyChat_showsTheInvitation() =
        runComposeUiTest {
            show()
            onNodeWithText(context.getString(R.string.empty_title)).assertIsDisplayed()
        }

    @Test
    fun emptyChat_isCentredWhenItFits() =
        runComposeUiTest {
            setContent { WandertTheme { EmptyChat(Modifier.height(600.dp).testTag("empty")) } }
            val area = onNodeWithTag("empty").getUnclippedBoundsInRoot()
            val picture = onNodeWithContentDescription(context.getString(R.string.empty_illustration))
                .getUnclippedBoundsInRoot()
            val body = onNodeWithText(context.getString(R.string.empty_body)).getUnclippedBoundsInRoot()

            val above = picture.top - area.top
            assertTrue(above > 0.dp)
            above.assertIsEqualTo(area.bottom - body.bottom, "space above and below", tolerance = 1.dp)
        }

    @Test
    fun emptyChat_scrollsToItsTextWhenShort() =
        runComposeUiTest {
            // As short as a phone in landscape: the picture alone is taller than the room it gets.
            setContent {
                WandertTheme {
                    ChatScreen(
                        state = ChatState(),
                        surfaces = emptyList(),
                        scripted = false,
                        onAction = {},
                        modifier = Modifier.height(360.dp),
                    )
                }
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
    fun scriptSegment_picksTheScriptedAgent() =
        runComposeUiTest {
            show()
            onNodeWithText(context.getString(R.string.agent_live)).assertIsSelected()
            onNodeWithText(context.getString(R.string.agent_script)).performClick()
            assertEquals(listOf(ChatAction.OnScriptedChange(true)), actions)
        }

    @Test
    fun wireButton_opensTheWireWithItsMessages() =
        runComposeUiTest {
            show(ChatState(wire = Wire().received("not json").sent(ACTION)))
            onNodeWithContentDescription(context.getString(R.string.show_wire)).performClick()

            onNodeWithText(context.getString(R.string.wire_title)).assertIsDisplayed()
            onNodeWithText(context.getString(R.string.wire_count, "1", "1")).assertIsDisplayed()
            onNodeWithText("↓ not json").assertIsDisplayed()
            onNodeWithText("↑ action start_hike reply1").performClick()
            onNodeWithText("\"name\": \"start_hike\"", substring = true).assertIsDisplayed()
        }

    @Test
    fun wireButton_showsItsWholeMarkAtTheLargestFontSize() =
        runComposeUiTest {
            setContent {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                    WandertTheme {
                        ChatScreen(
                            state = ChatState(),
                            surfaces = emptyList(),
                            scripted = false,
                            onAction = {},
                        )
                    }
                }
            }
            val layouts = mutableListOf<TextLayoutResult>()
            onNodeWithContentDescription(context.getString(R.string.show_wire))
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }

            val mark = layouts.single()
            assertEquals(1, mark.lineCount)
            assertFalse(mark.hasVisualOverflow)
        }

    @Test
    fun logo_showsItsWholeNameAtTheLargestFontSize() =
        runComposeUiTest {
            setContent {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                    WandertTheme {
                        ChatScreen(
                            state = ChatState(),
                            surfaces = emptyList(),
                            scripted = false,
                            onAction = {},
                            // A narrow phone, where the app bar has the least room.
                            modifier = Modifier.width(360.dp),
                        )
                    }
                }
            }
            val layouts = mutableListOf<TextLayoutResult>()
            onNodeWithText("wandert.").performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }

            assertFalse(layouts.single().hasVisualOverflow)
        }

    @Test
    fun wireSheet_followsNewMessagesUntilTheUserReads() =
        runComposeUiTest {
            var state by mutableStateOf(ChatState(wire = Wire((0..99).map { Wire.Entry(false, "line $it") })))
            setContent {
                WandertTheme { ChatScreen(state = state, surfaces = emptyList(), scripted = false, onAction = {}) }
            }
            onNodeWithContentDescription(context.getString(R.string.show_wire)).performClick()
            onNodeWithText("↓ line 99").assertIsDisplayed()

            state = state.copy(wire = state.wire.received("line 100").received("line 101"))
            onNodeWithText("↓ line 101").assertIsDisplayed()

            val list = onNode(hasScrollToIndexAction() and hasAnyDescendant(hasText("↓ line", substring = true)))
            list.performTouchInput { swipeDown() }
            state = state.copy(wire = state.wire.received("line 102"))
            onNodeWithText("↓ line 102").assertDoesNotExist()

            repeat(3) { list.performTouchInput { swipeUp() } }
            state = state.copy(wire = state.wire.received("line 103"))
            onNodeWithText("↓ line 103").assertIsDisplayed()

            onNodeWithText("↓ line 103").performClick()
            state = state.copy(wire = Wire(state.wire.entries + List(60) { Wire.Entry(false, "later $it") }))
            onNodeWithText("↓ line 103").assertIsDisplayed()
        }

    @Test
    fun wireSheet_keepsItsPlaceWhenRestored() =
        runComposeUiTest {
            // Leaving and re-entering the holder saves and restores the screen, as a rotation does.
            var shown by mutableStateOf(true)
            val state = ChatState(wire = Wire((0..99).map { Wire.Entry(false, "line $it") }))
            setContent {
                val holder = rememberSaveableStateHolder()
                WandertTheme {
                    if (shown) {
                        holder.SaveableStateProvider("chat") {
                            ChatScreen(state = state, surfaces = emptyList(), scripted = false, onAction = {})
                        }
                    }
                }
            }
            onNodeWithContentDescription(context.getString(R.string.show_wire)).performClick()
            onNode(hasScrollToIndexAction() and hasAnyDescendant(hasText("↓ line", substring = true)))
                .performTouchInput { swipeDown() }
            onNodeWithText("↓ line 99").assertDoesNotExist()

            shown = false
            waitForIdle()
            shown = true
            onNodeWithText(context.getString(R.string.wire_title)).assertIsDisplayed()
            onNodeWithText("↓ line 99").assertDoesNotExist()
        }

    private companion object {
        const val ACTION = """{"action":{"name":"start_hike","surfaceId":"reply1"}}"""
        const val SUGGESTION = "Easy 2-hour hike"
    }
}
