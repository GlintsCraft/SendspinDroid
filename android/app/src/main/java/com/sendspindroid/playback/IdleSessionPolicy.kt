package com.sendspindroid.playback

/**
 * How long a TV keeps its media session once nothing needs it.
 *
 * Media3 sessions are active for as long as they exist, and on Android TV
 * Cast built-in reports an active session as the current media, even a paused
 * one with nothing in it. So on a TV the session exists only while the app is
 * on screen or the group is playing. Other devices keep it always.
 */
object IdleSessionPolicy {

    /** Kept this long after playback stops, so the remote can still resume it. */
    const val RESUME_GRACE_MS = 60_000L

    /** Rides out the gap while one activity of the app replaces another. */
    const val SETTLE_MS = 2_000L

    /**
     * Null: keep the session. Otherwise release it after this many
     * milliseconds.
     *
     * @param msSinceStopped time since the group stopped playing, or null if
     *   it has not played since the service started
     */
    fun releaseDelayMs(
        isTv: Boolean,
        appVisible: Boolean,
        playing: Boolean,
        otherAppHoldsOutput: Boolean,
        msSinceStopped: Long?,
    ): Long? {
        if (!isTv || appVisible) return null
        // Another app has taken the output for good: its session is the one
        // that should be seen, and there is nothing of ours left to resume.
        if (otherAppHoldsOutput) return SETTLE_MS
        if (playing) return null
        if (msSinceStopped == null) return SETTLE_MS
        return (RESUME_GRACE_MS - msSinceStopped).coerceAtLeast(SETTLE_MS)
    }
}
