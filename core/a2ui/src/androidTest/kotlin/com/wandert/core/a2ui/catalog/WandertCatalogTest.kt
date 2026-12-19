package com.wandert.core.a2ui.catalog

import android.graphics.Bitmap
import android.graphics.Color
import androidx.a2ui.compose.runtime.A2uiMessageParser
import androidx.a2ui.compose.runtime.A2uiMessageProcessor
import androidx.a2ui.compose.ui.testing.A2uiTestController
import androidx.a2ui.compose.ui.testing.A2uiTestSurface
import androidx.a2ui.model.processor.processInput
import androidx.a2ui.model.protocol.A2uiClientErrorMessage
import androidx.a2ui.model.protocol.A2uiComponentPayload
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wandert.core.designsystem.theme.WandertTheme
import java.io.File
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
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
    fun catalog_offersImage() {
        val names = catalog.components.map { it.name }
        assertTrue("Image is not offered: $names", "Image" in names)
    }

    // .invalid never resolves, so this fails offline too.
    @Test
    fun brokenPhoto_showsOurErrorTile() =
        showsOurErrorTile("https://photo.invalid/steinhof.jpg")

    /** The prompt's photo for a hike that has none. */
    @Test
    fun blankPhoto_showsOurErrorTile() =
        showsOurErrorTile("")

    @Test
    fun loadedPhoto_replacesTheTile() =
        runComposeUiTest {
            val photo = File(context.cacheDir, "red.png")
            photo.outputStream().use { out ->
                Bitmap
                    .createBitmap(40, 40, Bitmap.Config.ARGB_8888)
                    .apply { eraseColor(Color.RED) }
                    .compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            val controller = A2uiTestController(
                catalog = catalog,
                initialComponents = listOf(
                    A2uiComponentPayload("root", "Image", mapOf("url" to "file://${photo.path}")),
                ),
            )
            val surface = controller.start()
            setContent { WandertTheme { Box(Modifier.testTag("photo")) { A2uiTestSurface(surface) } } }

            waitUntil(timeoutMillis = 10_000) {
                val shown = onNodeWithTag("photo").captureToImage().asAndroidBitmap()
                shown.getPixel(shown.width / 2, shown.height / 2) == Color.RED
            }
        }

    private fun showsOurErrorTile(url: String) =
        runComposeUiTest {
            val controller = A2uiTestController(
                catalog = catalog,
                initialComponents = listOf(A2uiComponentPayload("root", "Image", mapOf("url" to url))),
            )
            val surface = controller.start()
            setContent { WandertTheme { A2uiTestSurface(surface) } }

            waitUntil(
                timeoutMillis = 10_000,
            ) { onAllNodes(hasText("Photo unavailable")).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithText("Photo unavailable").assertIsDisplayed()
            assertTrue(controller.outboundErrors.toString(), controller.outboundErrors.isEmpty())
        }

    @Test
    fun brandButton_dispatchesItsAction() =
        runComposeUiTest {
            val controller = A2uiTestController(
                catalog = catalog,
                initialComponents = listOf(
                    A2uiComponentPayload(
                        "root",
                        "Button",
                        mapOf("child" to "label", "action" to mapOf("event" to mapOf("name" to "go"))),
                    ),
                    A2uiComponentPayload("label", "Text", mapOf("text" to "Show route")),
                ),
            )
            val surface = controller.start()
            setContent { WandertTheme { A2uiTestSurface(surface) } }

            onNodeWithText("Show route").performClick()
            waitForIdle()
            controller.waitForIdle()

            assertEquals("go", controller.outboundEvents.single().type)
        }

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

    /** Through the real processor: the test controller refuses an unknown component before the app sees it. */
    @Test
    fun componentOutsideTheCatalog_isRefusedAndReported() =
        runBlocking {
            val processor = A2uiMessageProcessor(catalogs = listOf(catalog))
            val parser = A2uiMessageParser()
            // Subscribed before anything is sent: the processor drops events nobody collects.
            val reported = async(start = CoroutineStart.UNDISPATCHED) {
                withTimeout(5_000) { processor.outboundEvents.first() }
            }
            val processing = launch(Dispatchers.Default) { processor.collectMessages() }

            listOf(
                """{"version":"v0.9.1","createSurface":{"surfaceId":"reply1","catalogId":"$WANDERT_CATALOG_ID"}}""",
                """{"version":"v0.9.1","updateComponents":{"surfaceId":"reply1","components":[""" +
                    """{"id":"root","component":"PayNowWebView","url":"https://pay.example/checkout"}]}}""",
            ).forEach { processor.processInput(parser, it) }
            val error = reported.await() as A2uiClientErrorMessage
            processing.cancel()

            assertEquals("VALIDATION_FAILED", error.code)
            assertEquals("reply1", error.surfaceId)
            assertTrue(error.message, "PayNowWebView" in error.message)
        }

    @Test
    fun schema_listsHikeComponents() {
        val schema = wandertCatalogSchema(context)
        assertTrue(schema.contains("ElevationProfile"))
        assertTrue(schema.contains("TrailProgress"))
        assertTrue(schema.contains("HikeSummary"))
    }

    @Test
    fun hikeSummary_showsItsStats() =
        runComposeUiTest {
            val controller = A2uiTestController(
                catalog = catalog,
                initialComponents = listOf(
                    A2uiComponentPayload(
                        "root",
                        "HikeSummary",
                        mapOf(
                            "name" to "Kahlenberg loop",
                            "distance" to "7.0 km",
                            "time" to "1:45 h",
                            "ascent" to "+250 m",
                            "highest" to "484 m",
                        ),
                    ),
                ),
            )
            val surface = controller.start()
            setContent { WandertTheme { A2uiTestSurface(surface) } }

            listOf(
                "Hike done",
                "Kahlenberg loop",
                "Distance",
                "7.0 km",
                "1:45 h",
                "+250 m",
                "Highest point",
                "484 m",
            ).forEach { onNodeWithText(it).assertIsDisplayed() }
            assertTrue(controller.outboundErrors.toString(), controller.outboundErrors.isEmpty())
        }

    @Test
    fun elevationProfile_dataUpdateMovesMarker() =
        runComposeUiTest {
            val controller = A2uiTestController(
                catalog = catalog,
                initialComponents = listOf(
                    A2uiComponentPayload(
                        "root",
                        "ElevationProfile",
                        mapOf(
                            "points" to path("/points"),
                            "positionIndex" to path("/pos"),
                            "km" to 6.5,
                            "label" to "Leopoldsberg",
                        ),
                    ),
                ),
                initialData = mapOf(
                    "points" to listOf(190, 220, 260, 310, 360, 410, 440, 420, 370, 300, 240, 200),
                    "pos" to 3,
                ),
            )
            val surface = controller.start()
            setContent { WandertTheme { A2uiTestSurface(surface) } }

            val atStart = "Leopoldsberg elevation chart, marker at point 4 of 12, 310 m"
            onNodeWithContentDescription(atStart).assertIsDisplayed()
            onNodeWithText("ElevationProfile").assertIsDisplayed()
            onNodeWithText("0 km").assertIsDisplayed()
            onNodeWithText("310 m").assertIsDisplayed()
            onNodeWithText("6.5 km").assertIsDisplayed()

            controller.updateData("/pos", 5)
            controller.waitForIdle()

            val moved = "Leopoldsberg elevation chart, marker at point 6 of 12, 410 m"
            onNodeWithContentDescription(moved).assertIsDisplayed()
            assertTrue(controller.outboundErrors.toString(), controller.outboundErrors.isEmpty())
        }

    @Test
    fun trailProgress_showsUpdatedValues() =
        runComposeUiTest {
            val controller = A2uiTestController(
                catalog = catalog,
                initialComponents = listOf(
                    A2uiComponentPayload(
                        "root",
                        "TrailProgress",
                        mapOf(
                            "kmDone" to path("/progress/kmDone"),
                            "kmLeft" to path("/progress/kmLeft"),
                            "eta" to path("/progress/eta"),
                            "nextJunction" to path("/progress/nextJunction"),
                        ),
                    ),
                ),
                initialData = mapOf(
                    "progress" to mapOf(
                        "kmDone" to 0,
                        "kmLeft" to 7,
                        "eta" to "11:45",
                        "nextJunction" to "Nussdorf gate",
                    ),
                ),
            )
            val surface = controller.start()
            setContent { WandertTheme { A2uiTestSurface(surface) } }
            onNodeWithText("→ Nussdorf gate").assertIsDisplayed()
            onNodeWithText("TrailProgress").assertIsDisplayed()

            controller.updateData(
                "/progress",
                mapOf("kmDone" to 2.9, "kmLeft" to 4.1, "eta" to "11:42", "nextJunction" to "Josefinenhütte"),
            )
            controller.waitForIdle()

            onNodeWithText("2.9").assertIsDisplayed()
            onNodeWithText("4.1").assertIsDisplayed()
            onNodeWithText("11:42").assertIsDisplayed()
            onNodeWithText("→ Josefinenhütte").assertIsDisplayed()
            assertTrue(controller.outboundErrors.toString(), controller.outboundErrors.isEmpty())
        }

    @Test
    fun startHike_dispatchesTheWholeGeneratedHike() =
        runComposeUiTest {
            val hike = mapOf(
                "name" to "Nasenweg to Leopoldsberg",
                "km" to 6,
                "points" to listOf(170, 290, 420, 240),
                "junctions" to listOf("Nasenweg", "Leopoldsberg"),
            )
            val controller = A2uiTestController(
                catalog = catalog,
                initialComponents = listOf(
                    A2uiComponentPayload(
                        "root",
                        "Button",
                        mapOf(
                            "child" to "label",
                            "action" to mapOf(
                                "event" to mapOf(
                                    "name" to "start_hike",
                                    "context" to mapOf("trail" to path("/hikes/0")),
                                ),
                            ),
                        ),
                    ),
                    A2uiComponentPayload("label", "Text", mapOf("text" to "Start here")),
                ),
                initialData = mapOf("hikes" to listOf(hike)),
            )
            val surface = controller.start()
            setContent { WandertTheme { A2uiTestSurface(surface) } }

            onNodeWithText("Start here").performClick()
            waitForIdle()
            controller.waitForIdle()

            val event = controller.outboundEvents.single()
            assertEquals("start_hike", event.type)
            assertEquals(hike, event.context["trail"])
        }

    private fun path(p: String) =
        mapOf("path" to p)
}
