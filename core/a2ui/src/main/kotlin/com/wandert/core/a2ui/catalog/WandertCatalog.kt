package com.wandert.core.a2ui.catalog

import android.content.Context
import androidx.a2ui.compose.ui.A2uiCatalog
import androidx.a2ui.compose.ui.catalog.A2uiBasicCatalogV1
import androidx.a2ui.compose.ui.toJsonSchemaString
import androidx.compose.material3.a2ui.catalog.MaterialA2uiBasicCatalogV1Defaults
import androidx.compose.material3.a2ui.catalog.materialA2uiBasicCatalogV1

/** Our own catalog id. The agent sets it on every `createSurface`. */
const val WANDERT_CATALOG_ID = "https://wandert.example/catalogs/wandert/v1/catalog.json"

/**
 * The components the agent may use: the Basic Catalog's.
 *
 * @param context Context for the Basic Catalog's functions, such as formatting dates.
 * @return The catalog under [WANDERT_CATALOG_ID].
 */
fun wandertCatalog(context: Context): A2uiCatalog {
    val basic = materialA2uiBasicCatalogV1(
        // shortcut: Image draws nothing; hike photos load once the app has an image loader.
        image = MaterialA2uiBasicCatalogV1Defaults.image { _, _, _, _, _ -> },
        video = MaterialA2uiBasicCatalogV1Defaults.video { _, _, _ -> },
        audioPlayer = MaterialA2uiBasicCatalogV1Defaults.audioPlayer { _, _, _, _ -> },
        functions = A2uiBasicCatalogV1.Functions(context),
    )
    return A2uiCatalog(
        catalogId = WANDERT_CATALOG_ID,
        components = basic.components,
        functions = basic.functions,
        themeSchema = basic.themeSchema,
    )
}

/** The catalog as JSON schema, to tell a model what it may use. */
fun wandertCatalogSchema(context: Context): String =
    wandertCatalog(context).toJsonSchemaString()
