package com.wandert.core.a2ui.catalog

import android.content.Context
import androidx.a2ui.compose.ui.A2uiCatalog
import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
import androidx.a2ui.compose.ui.toJsonSchemaString
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.a2ui.catalog.A2uiImageRenderer
import androidx.compose.material3.a2ui.catalog.MaterialA2uiBasicCatalogV1Defaults
import androidx.compose.material3.a2ui.catalog.materialA2uiBasicCatalogV1
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.wandert.core.a2ui.components.BrandButton
import com.wandert.core.a2ui.components.BrandCard
import com.wandert.core.a2ui.components.ElevationProfile
import com.wandert.core.a2ui.components.HikeSummary
import com.wandert.core.a2ui.components.TrailProgress
import com.wandert.core.designsystem.component.imageplaceholder.AppImagePlaceholder

/** Our own catalog id. The agent sets it on every `createSurface`. */
const val WANDERT_CATALOG_ID = "https://wandert.example/catalogs/wandert/v1/catalog.json"

/**
 * The components the agent may use: the Basic Catalog's (Button and Card in our brand), plus our own
 * [ElevationProfile], [TrailProgress] and [HikeSummary].
 *
 * @param context Context for the Basic Catalog's functions, such as formatting dates.
 * @return The catalog under [WANDERT_CATALOG_ID].
 */
fun wandertCatalog(context: Context): A2uiCatalog {
    val basic = materialA2uiBasicCatalogV1(
        button = BrandButton,
        card = BrandCard,
        image = MaterialA2uiBasicCatalogV1Defaults.image(CoilA2uiImageRenderer),
        video = MaterialA2uiBasicCatalogV1Defaults.video { _, _, _ -> },
        audioPlayer = MaterialA2uiBasicCatalogV1Defaults.audioPlayer { _, _, _, _ -> },
        functions = A2uiBasicCatalogV1.Functions(context),
    )
    return A2uiCatalog(
        catalogId = WANDERT_CATALOG_ID,
        components = basic.components + listOf(ElevationProfile, TrailProgress, HikeSummary),
        functions = basic.functions,
        themeSchema = basic.themeSchema,
    )
}

/** The catalog as JSON schema, to tell a model what it may use. Branding Button or Card doesn't change it. */
fun wandertCatalogSchema(context: Context): String =
    wandertCatalog(context).toJsonSchemaString()

/**
 * Loads Basic Catalog images with Coil (the app-wide loader from WandertApp).
 * The agent sends a URL, the app decides how loading and failure look.
 */
private object CoilA2uiImageRenderer : A2uiImageRenderer {
    @Composable
    override fun Image(
        url: String,
        contentDescription: String?,
        contentScale: ContentScale,
        modifier: Modifier,
        onError: (Throwable?) -> Unit,
    ) {
        var state by remember { mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty) }
        Box(modifier, propagateMinConstraints = true) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                contentScale = contentScale,
                // Failures are not forwarded to onError: the library would swap our tile for its generic error chip.
                onState = { state = it },
            )
            if (state !is AsyncImagePainter.State.Success) {
                AppImagePlaceholder(failed = state is AsyncImagePainter.State.Error)
            }
        }
    }
}
