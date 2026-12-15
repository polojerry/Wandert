package com.wandert.feature.chat.domain

import kotlinx.coroutines.flow.Flow

/**
 * Follows the hiker along a trail. App-side, not part of the agent: GPS would drive it in
 * a real app.
 */
interface HikeTracker {
    /**
     * Starts following the hike that a [START_HIKE] tap names.
     *
     * @param context Context of the [START_HIKE] action: the hike the AI generated, as `trail`.
     * @return The hike as A2UI JSON messages, one per emission: the [HIKE_SURFACE_ID] surface, then its
     *   progress updates. Null if there is nothing to walk along.
     */
    fun track(context: Map<String, Any?>): Flow<String>?

    /** Pauses the walk [track] last returned, or resumes it if it is paused. */
    fun togglePause()

    /** Ends the walk [track] last returned: its surface turns into a summary of what was walked. */
    fun end()
}

/** The surface a [HikeTracker] draws the hike on and keeps updating. */
const val HIKE_SURFACE_ID = "progress"

/** The action a trail card's "Start here" button dispatches. The agent's prompt names it too. */
const val START_HIKE = "start_hike"

/** The action of the hike surface's Pause button, which also resumes. */
const val PAUSE_HIKE = "pause_hike"

/** The action of the hike surface's End hike button. */
const val END_HIKE = "end_hike"
