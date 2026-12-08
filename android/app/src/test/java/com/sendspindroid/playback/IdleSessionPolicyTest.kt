package com.sendspindroid.playback

import com.sendspindroid.playback.IdleSessionPolicy.RESUME_GRACE_MS
import com.sendspindroid.playback.IdleSessionPolicy.SETTLE_MS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IdleSessionPolicyTest {

    private fun delay(
        isTv: Boolean = true,
        appVisible: Boolean = false,
        playing: Boolean = false,
        otherAppHoldsOutput: Boolean = false,
        msSinceStopped: Long? = null,
    ) = IdleSessionPolicy.releaseDelayMs(
        isTv, appVisible, playing, otherAppHoldsOutput, msSinceStopped
    )

    @Test
    fun `a device that is not a TV keeps its session`() {
        assertNull(delay(isTv = false))
        assertNull(delay(isTv = false, otherAppHoldsOutput = true))
    }

    @Test
    fun `kept while the app is on screen`() {
        assertNull(delay(appVisible = true))
    }

    @Test
    fun `kept while the group plays`() {
        assertNull(delay(playing = true))
    }

    @Test
    fun `released soon when nothing has played`() {
        assertEquals(SETTLE_MS, delay())
    }

    @Test
    fun `kept for the rest of the grace period after playback stops`() {
        assertEquals(RESUME_GRACE_MS, delay(msSinceStopped = 0))
        assertEquals(RESUME_GRACE_MS - 10_000, delay(msSinceStopped = 10_000))
        assertEquals(SETTLE_MS, delay(msSinceStopped = RESUME_GRACE_MS * 2))
    }

    @Test
    fun `released soon when another app takes the output`() {
        assertEquals(SETTLE_MS, delay(otherAppHoldsOutput = true, msSinceStopped = 0))
        assertEquals(SETTLE_MS, delay(otherAppHoldsOutput = true, playing = true))
    }
}
