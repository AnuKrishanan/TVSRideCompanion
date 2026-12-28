package dev.tvsopen.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RideStatsTest {
    @Test
    fun `top speed only rises`() {
        var s = RideStats()
        for ((i, v) in listOf(40, 94, 60).withIndex()) s = s.onSample(v, 30, 0, 1000L * (i + 1))
        assertEquals(94, s.topSpeedKmh)
    }

    @Test
    fun `a run counts when the value changes, not for the value already showing`() {
        var s = RideStats()
        // Connection starts with 7.5 s left over from an earlier ride.
        s = s.onSample(0, 20, 75, 1000)
        s = s.onSample(30, 60, 75, 2000)
        s = s.onSample(60, 120, 103, 3000)   // new run: 10.3 s
        s = s.onSample(10, 30, 150, 4000)    // 15.0 s timeout: ignored
        s = s.onSample(60, 120, 67, 5000)    // new run: 6.7 s
        assertEquals(listOf(10.3, 6.7), s.runsSec)
    }

    @Test
    fun `throttle time is bucketed and gaps are capped`() {
        var s = RideStats()
        s = s.onSample(20, 21, 0, 1000)      // first sample only sets the clock
        s = s.onSample(20, 21, 0, 2000)      // closed 1000
        s = s.onSample(30, 50, 0, 3000)      // moderate 1000
        s = s.onSample(50, 120, 0, 4000)     // hard 1000
        s = s.onSample(50, 120, 0, 60_000)   // 56 s gap counts as 3000, hard
        assertEquals(1000L, s.closedMs)
        assertEquals(1000L, s.moderateMs)
        assertEquals(4000L, s.hardMs)
        assertEquals(16, s.percent(s.closedMs))
        assertNull(RideStats().percent(0))
    }

    @Test
    fun `standing still adds no throttle time`() {
        var s = RideStats().onSample(0, 21, 0, 1000)
        s = s.onSample(0, 21, 0, 2000)
        assertEquals(0L, s.throttleMs)
    }
}
