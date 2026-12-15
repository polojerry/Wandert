package com.wandert.core.a2ui.components

import androidx.a2ui.compose.runtime.A2uiComponentProperties
import androidx.a2ui.compose.runtime.A2uiComponentScope
import androidx.a2ui.compose.runtime.A2uiProperty
import androidx.a2ui.compose.ui.A2uiComponent
import androidx.a2ui.model.schema.A2uiAnySchema
import androidx.a2ui.model.schema.A2uiArraySchema
import androidx.a2ui.model.schema.A2uiNumberSchema
import androidx.a2ui.model.schema.A2uiSchemaKeyword
import androidx.a2ui.model.schema.commontypes.A2uiDataBindingSchema
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wandert.core.designsystem.component.elevationchart.AppElevationChart
import com.wandert.core.designsystem.component.hikesummary.AppHikeSummary
import com.wandert.core.designsystem.component.trailprogress.AppTrailProgress

/**
 * Live progress of the hike under way, drawn by [AppTrailProgress]. Every value is usually bound to a
 * data path the app updates as you walk.
 */
internal object TrailProgress : A2uiComponent {
    private val kmDone = A2uiProperty.dynamicNumber(
        "kmDone",
        required = true,
        description = "Kilometres walked so far, for example 2.9.",
    )
    private val kmLeft = A2uiProperty.dynamicNumber(
        "kmLeft",
        required = true,
        description = "Kilometres left to the end of the route, for example 4.1.",
    )
    private val eta = A2uiProperty.dynamicString(
        "eta",
        description = "Expected arrival time at the end of the route, as clock time, for example \"11:42\".",
    )
    private val nextJunction = A2uiProperty.dynamicString(
        "nextJunction",
        description = "Name of the next junction or landmark on the route, for example \"Josefinenhütte\".",
    )

    override val name = "TrailProgress"
    override val description =
        "Live progress card for the hike in progress: a progress bar, km done, km left and arrival time, " +
            "plus the next junction. Bind the values to data paths the app keeps updating."
    override val properties = listOf(kmDone, kmLeft, eta, nextJunction)

    @Composable
    override fun A2uiComponentScope.Content(properties: A2uiComponentProperties, modifier: Modifier) {
        AppTrailProgress(
            tag = name,
            kmDone = properties.bind(kmDone)?.toFloat(),
            kmLeft = properties.bind(kmLeft)?.toFloat(),
            eta = properties.bind(eta),
            nextJunction = properties.bind(nextJunction),
            modifier = modifier,
        )
    }
}

/** Elevation chart of a route with the hiker's position marked on it. */
internal object ElevationProfile : A2uiComponent {
    // shortcut: alpha02 has no dynamic number list, so points is a custom dynamic property
    // (array of numbers or a path); switch once the library offers one.
    private val points = A2uiProperty.dynamicCustom(
        key = "points",
        schema = A2uiAnySchema(
            description = "Elevation in metres, sampled evenly along the route from start to end. " +
                "An array of numbers, or a data binding {\"path\": ...} to one.",
            keywords = listOf(
                A2uiSchemaKeyword.OneOf(
                    listOf(
                        A2uiArraySchema(items = A2uiNumberSchema()),
                        A2uiDataBindingSchema.DEFAULT_INSTANCE,
                    ),
                ),
            ),
        ),
        safeCast = { v -> (v as? List<*>)?.mapNotNull { (it as? Number)?.toFloat() } },
        required = true,
    )
    private val positionIndex = A2uiProperty.dynamicNumber(
        "positionIndex",
        description = "Index into points where the hiker is now (0 = start). Omit to hide the position marker.",
    )
    private val km = A2uiProperty.dynamicNumber(
        "km",
        description = "Length of the route in kilometres, for example 6.5, shown under the end of the chart. " +
            "Omit it if unknown.",
    )
    private val label =
        A2uiProperty.dynamicString("label", description = "Short caption, usually the route name.")

    override val name = "ElevationProfile"
    override val description =
        "Elevation chart of a hiking route; marker shows the hiker's current position. " +
            "points is a list of numbers, so bind it to a data path (or pass a literal array)."
    override val properties = listOf(points, positionIndex, km, label)

    @Composable
    override fun A2uiComponentScope.Content(properties: A2uiComponentProperties, modifier: Modifier) {
        AppElevationChart(
            tag = name,
            points = properties.bind(points).orEmpty(),
            positionIndex = properties.bind(positionIndex)?.toInt(),
            km = properties.bind(km)?.toFloat(),
            caption = properties.bind(label).orEmpty(),
            modifier = modifier,
        )
    }
}

/** "Hike done" card for a finished hike: the trail's name and what was walked. */
internal object HikeSummary : A2uiComponent {
    private val trailName = A2uiProperty.dynamicString(
        "name",
        description = "Name of the trail that was walked, for example \"Kahlenberg loop\".",
    )
    private val distance = A2uiProperty.dynamicString(
        "distance",
        description = "Distance walked, formatted with its unit, for example \"7.0 km\".",
    )
    private val time = A2uiProperty.dynamicString(
        "time",
        description = "Time taken, as hours and minutes, for example \"2:04 h\".",
    )
    private val ascent = A2uiProperty.dynamicString(
        "ascent",
        description = "Total ascent, formatted with its unit, for example \"+250 m\".",
    )
    private val highest = A2uiProperty.dynamicString(
        "highest",
        description = "Highest point reached, formatted with its unit, for example \"484 m\".",
    )

    override val name = "HikeSummary"
    override val description =
        "Summary of a finished hike: a check mark, \"Hike done\", the trail name and a grid of distance, time, " +
            "ascent and highest point. Omitted values are left out."
    override val properties = listOf(trailName, distance, time, ascent, highest)

    @Composable
    override fun A2uiComponentScope.Content(properties: A2uiComponentProperties, modifier: Modifier) {
        AppHikeSummary(
            name = properties.bind(trailName),
            distance = properties.bind(distance),
            time = properties.bind(time),
            ascent = properties.bind(ascent),
            highest = properties.bind(highest),
            modifier = modifier,
        )
    }
}
