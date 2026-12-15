package com.wandert.feature.chat.data.hike

import com.wandert.feature.chat.domain.HikeTracker
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Tracks a [fakeWalk] along a hike the AI made up, instead of reading GPS.
 *
 * @param catalogId The catalog the hike surface renders with.
 */
class FakeHikeTracker(private val catalogId: String) : HikeTracker {
    /** The latest walk's state; each walk gets its own, so an old one can't be resumed. */
    private var state = MutableStateFlow(WalkState.Walking)

    override fun track(context: Map<String, Any?>): Flow<String>? {
        val trail = generatedTrail(context["trail"]) ?: return null
        state = MutableStateFlow(WalkState.Walking)
        return fakeWalk(trail, catalogId, state)
    }

    override fun togglePause() =
        state.update {
            when (it) {
                WalkState.Walking -> WalkState.Paused
                WalkState.Paused -> WalkState.Walking
                WalkState.Ended -> WalkState.Ended
            }
        }

    override fun end() {
        state.value = WalkState.Ended
    }

    /**
     * The hike the model made up, or null if it can't be walked: none of its values can be
     * trusted.
     */
    @Suppress("ReturnCount") // one guard per untrusted value reads better than a nested chain
    private fun generatedTrail(data: Any?): Trail? {
        val hike = data as? Map<*, *> ?: return null

        val km = (hike["km"] as? Number)
            ?.toDouble()
            ?.takeIf { it in KM }
            ?: return null

        val points = hike["points"]
            .asListOf<Number>()
            ?.map(Number::toDouble)
            ?.takeIf { it.size in POINTS && it.all(Double::isFinite) }
            ?: return null

        val junctions = hike["junctions"]
            .asListOf<String>()
            ?.takeIf { it.isNotEmpty() && it.none(String::isBlank) }
            ?: return null

        return Trail(
            name = hike["name"] as? String ?: "",
            km = km,
            points = points.map(Double::roundToInt),
            junctions = junctions,
        )
    }

    /** This value as a list of [T], or null if it isn't a list or any item isn't a [T]. */
    private inline fun <reified T> Any?.asListOf(): List<T>? {
        val list = this as? List<*> ?: return null
        return list.filterIsInstance<T>().takeIf { it.size == list.size }
    }

    private companion object {
        val KM = 0.1..60.0

        /** The walk takes a second per point, and needs two to go anywhere. */
        val POINTS = 2..40
    }
}
