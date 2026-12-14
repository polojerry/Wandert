package com.wandert.core.a2ui.catalog

import androidx.a2ui.compose.ui.testing.A2uiTestController
import androidx.a2ui.compose.ui.testing.A2uiTestSurface
import androidx.a2ui.model.protocol.A2uiComponentPayload
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wandert.core.designsystem.theme.WandertTheme
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The Wandert catalog, rendered through the real library. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class WandertCatalogTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val catalog = wandertCatalog(context)

    @Test
    fun brandCard_showsItsChild() =
        runComposeUiTest {
            val controller = A2uiTestController(
                catalog = catalog,
                initialComponents = listOf(
                    A2uiComponentPayload("root", "Card", mapOf("child" to "title")),
                    A2uiComponentPayload("title", "Text", mapOf("text" to "Kahlenberg loop")),
                ),
            )
            val surface = controller.start()
            setContent { WandertTheme { A2uiTestSurface(surface) } }

            onNodeWithText("Kahlenberg loop").assertIsDisplayed()
            assertTrue(controller.outboundErrors.toString(), controller.outboundErrors.isEmpty())
        }
}
