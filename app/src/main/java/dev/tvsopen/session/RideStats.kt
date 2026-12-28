// Per-ride detail worked out on the phone from live frames.
//
// Throttle is the 0x10 byte-10 reading (raw, /2 for percent). On the Ntorq 150
// SX it idles at 20-21 and reaches about 150 at full throttle (2026-12-23 log).
// It is a throttle indicator, not a Street/Race or Eco/Power mode flag.

package dev.tvsopen.session

data class RideStats(
    val topSpeedKmh: Int = 0,
    /** 0-60 run times in seconds, in the order they were recorded. */
    val runsSec: List<Double> = emptyList(),
    val closedMs: Long = 0,
    val moderateMs: Long = 0,
    val hardMs: Long = 0,
    // Not saved: used to spot a *new* run and to time samples.
    val lastRunRaw: Int? = null,
    val lastAtMs: Long = 0,
) {
    val throttleMs: Long get() = closedMs + moderateMs + hardMs

    /** Share of moving time, 0..100, or null before any has been recorded. */
    fun percent(ms: Long): Int? = if (throttleMs > 0) (ms * PERCENT / throttleMs).toInt() else null

    companion object {
        const val CLOSED_MAX_RAW = 22
        const val HARD_MIN_RAW = 80
        const val MAX_GAP_MS = 3_000L
        const val MAX_SPEED_KMH = 250
        const val MIN_RUN_RAW = 20
        const val MAX_RUN_RAW = 149
        const val PERCENT = 100
    }
}

/**
 * Fold one `0x10` sample into [this].
 *
 * [runRaw] is the cluster's latest 0-60 value in tenths of a second (0 when
 * none). The cluster keeps showing the last run, so a run counts only when the
 * value *changes* after the first sample of a connection; 15.0 s (a timed-out
 * attempt) and zero are ignored.
 */
fun RideStats.onSample(speedKmh: Int?, throttleRaw: Int?, runRaw: Int?, nowMs: Long): RideStats {
    var next = copy(lastAtMs = nowMs)
    if (speedKmh != null && speedKmh in (topSpeedKmh + 1)..RideStats.MAX_SPEED_KMH) {
        next = next.copy(topSpeedKmh = speedKmh)
    }
    if (runRaw != null) {
        val prev = lastRunRaw
        next = next.copy(lastRunRaw = runRaw)
        if (prev != null && runRaw != prev &&
            runRaw in RideStats.MIN_RUN_RAW..RideStats.MAX_RUN_RAW
        ) {
            next = next.copy(runsSec = runsSec + runRaw / 10.0)
        }
    }
    if (lastAtMs > 0 && throttleRaw != null && (speedKmh ?: 0) > 0) {
        val dt = (nowMs - lastAtMs).coerceIn(0L, RideStats.MAX_GAP_MS)
        next = when {
            throttleRaw <= RideStats.CLOSED_MAX_RAW -> next.copy(closedMs = closedMs + dt)
            throttleRaw >= RideStats.HARD_MIN_RAW -> next.copy(hardMs = hardMs + dt)
            else -> next.copy(moderateMs = moderateMs + dt)
        }
    }
    return next
}
