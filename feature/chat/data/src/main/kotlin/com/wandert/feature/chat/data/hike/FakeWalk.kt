package com.wandert.feature.chat.data.hike

import com.wandert.feature.chat.domain.END_HIKE
import com.wandert.feature.chat.domain.HIKE_SURFACE_ID
import com.wandert.feature.chat.domain.PAUSE_HIKE
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.JsonPrimitive

/**
 * A day hike the AI made up, as walked by the simulated walk. Its figures are the model's estimates.
 *
 * @property points Elevation in metres, sampled evenly along the route, for ElevationProfile.
 * @property junctions Named junctions in walking order, for TrailProgress's "next junction" line.
 */
internal data class Trail(
    val name: String,
    val km: Double,
    val points: List<Int>,
    val junctions: List<String>,
)

/** What the hiker's Pause and End hike buttons asked for. */
internal enum class WalkState { Walking, Paused, Ended }

/** Fake walking pace, used for the ETA and the summary's time. */
private const val PACE_KMH = 4.0

private val HH_MM = DateTimeFormatter.ofPattern("HH:mm")

/**
 * Stands in for GPS. Draws the [HIKE_SURFACE_ID] surface for [trail], then walks it one elevation point per second and
 * emits an `updateDataModel` on `/progress` for each step. Ended, or at the end of the route, the surface turns into
 * the [summary] and the flow completes.
 *
 * @param trail The hike to walk, already checked.
 * @param state What the Pause and End hike buttons asked for; the walk holds while it is [WalkState.Paused].
 * @param now The clock time the ETA counts from; the tests fix it.
 * @return The walk as A2UI JSON messages, one per emission.
 */
internal fun fakeWalk(
    trail: Trail,
    catalogId: String,
    state: StateFlow<WalkState>,
    now: () -> LocalTime = LocalTime::now,
): Flow<String> =
    flow {
        emit(createSurface(catalogId))
        emit(updateComponents())
        emit(trailData(trail))

        for (step in trail.points.indices) {
            if (step > 0 && !nextStep(state)) return@flow emit(summary(trail, step - 1))
            emit(walkStep(trail, step, now()))
        }
        nextStep(state) // A second on the last step, then the summary.
        emit(summary(trail, trail.points.lastIndex))
    }

/** Waits a full second of walking, and holds while paused. False once the hike is ended. */
private suspend fun FlowCollector<String>.nextStep(state: StateFlow<WalkState>): Boolean {
    while (true) {
        when (withTimeoutOrNull(1.seconds) { state.first { it != WalkState.Walking } }) {
            null, WalkState.Walking -> {
                return true
            }
            WalkState.Paused -> {
                emit(pauseLabel("Resume"))
                state.first { it != WalkState.Paused }
                emit(pauseLabel("Pause"))
            }
            WalkState.Ended -> {
                return false
            }
        }
    }
}

/** Km walked after [step] (an index into [Trail.points]). */
private fun Trail.kmAt(step: Int): Double =
    (km * step / points.lastIndex).roundKm()

private const val MINUTES_PER_HOUR = 60
private const val HUNDREDTHS = 100

/**
 * One step of the walk: where the hiker is, how far is left, the ETA and the next junction.
 *
 * @param step An index into [Trail.points].
 * @param now The clock time of this step, for the ETA.
 * @return The `updateDataModel` on `/progress`, as one line of JSON.
 */
internal fun walkStep(
    trail: Trail,
    step: Int,
    now: LocalTime,
): String {
    val kmDone = trail.kmAt(step)
    val kmLeft = (trail.km - kmDone).roundKm()
    val eta = now.plusMinutes((kmLeft / PACE_KMH * MINUTES_PER_HOUR).roundToLong()).format(HH_MM)
    val junction = trail.junctions[step * trail.junctions.size / trail.points.size]

    return oneLine(
        """
        {"version": "v0.9.1", "updateDataModel": {
          "surfaceId": "$HIKE_SURFACE_ID",
          "path": "/progress",
          "value": {
            "kmDone": $kmDone,
            "kmLeft": $kmLeft,
            "eta": "$eta",
            "nextJunction": ${quote(junction)},
            "positionIndex": $step
          }
        }}
        """,
    )
}

private fun createSurface(catalogId: String): String =
    oneLine(
        """
    {"version": "v0.9.1", "createSurface": {
      "surfaceId": "$HIKE_SURFACE_ID",
      "catalogId": "$catalogId"
    }}
    """,
    )

/**
 * The hike screen: the trail's name, its TrailProgress and its ElevationProfile, bound to `/trail` and `/progress`,
 * and the Pause and End hike buttons.
 */
private fun updateComponents(): String =
    oneLine(
        """
    {"version": "v0.9.1", "updateComponents": {
      "surfaceId": "$HIKE_SURFACE_ID",
      "components": [
        {"id": "root", "component": "Column", "children": ["title", "progress", "profile", "controls"],
         "align": "stretch"},
        {"id": "title", "component": "Text", "text": {"path": "/trail/name"}, "variant": "h3"},
        {"id": "progress", "component": "TrailProgress",
         "kmDone": {"path": "/progress/kmDone"},
         "kmLeft": {"path": "/progress/kmLeft"},
         "eta": {"path": "/progress/eta"},
         "nextJunction": {"path": "/progress/nextJunction"}},
        {"id": "profile", "component": "ElevationProfile",
         "points": {"path": "/trail/points"},
         "positionIndex": {"path": "/progress/positionIndex"},
         "km": {"path": "/trail/km"},
         "label": {"path": "/trail/name"}},
        {"id": "controls", "component": "Row", "children": ["pause", "end"]},
        {"id": "pause", "component": "Button", "weight": 1,
         "action": {"event": {"name": "$PAUSE_HIKE"}}, "child": "pauseLabel"},
        {"id": "pauseLabel", "component": "Text", "text": "Pause"},
        {"id": "end", "component": "Button", "weight": 1,
         "action": {"event": {"name": "$END_HIKE"}}, "child": "endLabel", "variant": "primary"},
        {"id": "endLabel", "component": "Text", "text": "End hike"}
      ]
    }}
    """,
    )

/** The Pause button's label, "Pause" or "Resume". */
private fun pauseLabel(text: String): String =
    oneLine(
        """
    {"version": "v0.9.1", "updateComponents": {
      "surfaceId": "$HIKE_SURFACE_ID",
      "components": [{"id": "pauseLabel", "component": "Text", "text": "$text"}]
    }}
    """,
    )

/**
 * The hike screen turned into "Hike done": a HikeSummary of what was walked, and the ElevationProfile,
 * whose marker already stands at the last step.
 *
 * @param step The last step reached, an index into [Trail.points].
 * @return The `updateComponents` that replaces the hike screen, as one line of JSON.
 */
internal fun summary(trail: Trail, step: Int): String {
    val walked = trail.points.take(step + 1)
    val km = trail.kmAt(step)
    val minutes = (km / PACE_KMH * MINUTES_PER_HOUR).roundToInt()
    val ascent = walked.zipWithNext { a, b -> maxOf(0, b - a) }.sum()

    val time = "${minutes / MINUTES_PER_HOUR}:${(minutes % MINUTES_PER_HOUR).toString().padStart(2, '0')} h"

    return oneLine(
        """
        {"version": "v0.9.1", "updateComponents": {
          "surfaceId": "$HIKE_SURFACE_ID",
          "components": [
            {"id": "root", "component": "Column", "children": ["summary", "profile"], "align": "stretch"},
            {"id": "summary", "component": "HikeSummary",
             "name": ${quote(trail.name)},
             "distance": "$km km",
             "time": "$time",
             "ascent": "+$ascent m",
             "highest": "${walked.max()} m"}
          ]
        }}
        """,
    )
}

/** The `/trail` data: the name for the title, the points and length for ElevationProfile. */
private fun trailData(trail: Trail): String =
    oneLine(
        """
    {"version": "v0.9.1", "updateDataModel": {
      "surfaceId": "$HIKE_SURFACE_ID",
      "path": "/trail",
      "value": {
        "name": ${quote(trail.name)},
        "km": ${trail.km},
        "points": ${trail.points}
      }
    }}
    """,
    )

/** [text] as a JSON string literal, quotes and line breaks escaped. */
private fun quote(text: String): String =
    JsonPrimitive(text).toString()

/**
 * [json] on one line, as the wire sends it. Not re-serialized: the template is already the wire text.
 * Model text (the name, junctions) must go in through [quote]: it escapes quotes and line breaks,
 * so joining lines is safe.
 */
private fun oneLine(json: String): String =
    json.lines().joinToString("") { it.trim() }

/** Rounded so the wire sheet shows 0.64, not 0.6363636363636364. */
private fun Double.roundKm(): Double =
    (this * HUNDREDTHS).roundToInt() / HUNDREDTHS.toDouble()
