// Ride history, computed on the phone.
//
// The official app's "My Rides" list, Total Rides and Last Ride all come from
// TVS's servers, tied to an account. This app has neither, so the same numbers
// are derived locally from what the cluster already sends: a ride is a
// connected period, its distance is the odometer delta, its duration is wall
// clock.
//
// The consequence is deliberate and stated in the UI: a ride recorded here
// exists only on this phone and is lost on uninstall. That is the price of
// having no account, and it is a fair trade for not needing one.

package dev.tvsopen.session

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/** One ride: a connected period, open or closed. */
data class Ride(
    val startedAt: Long,
    val endedAt: Long?,
    val distanceKm: Double,
    val stats: RideStats = RideStats(),
) {
    val inProgress: Boolean get() = endedAt == null

    fun durationMinutes(now: Long = System.currentTimeMillis()): Long {
        val end = endedAt ?: now
        return ((end - startedAt).coerceAtLeast(0L)) / 60_000L
    }
}

/**
 * Bounded local ride log.
 *
 * Keeps [MAX_RIDES] recent rides plus two running totals that survive the
 * window. Plain JSON in SharedPreferences: three numbers per ride, a dependency
 * would buy nothing, and the log has to be readable over `adb` when something
 * looks wrong.
 */
class RideLog(context: Context) {

    private val sp = context.applicationContext
        .getSharedPreferences("tvsride", Context.MODE_PRIVATE)

    private val _rides = MutableStateFlow(load())

    /**
     * Distance already recorded on a retained open ride from a previous
     * process. Session clears its odometer baseline on every connect, so
     * [update] receives only the new link's delta; without this base the
     * retained ride's earlier distance was overwritten with ~0.
     */
    private var retainedBaseKm = 0.0
    private var retainedRideStart: Long? = null

    /** Stats of the open ride, updated every frame, published at most every few seconds. */
    private var live = RideStats()
    private var lastPublishAt = 0L

    /** Most recent first. */
    val rides: StateFlow<List<Ride>> = _rides.asStateFlow()

    /** Every ride ever recorded, including ones the bounded window has dropped. */
    val totalRides: Int get() = sp.getInt(KEY_TOTAL, 0)

    /** Running total across all rides, not just the retained window. */
    val totalDistanceKm: Double
        get() = sp.getString(KEY_DIST, null)?.toDoubleOrNull() ?: 0.0

    private fun load(): List<Ride> = runCatching {
        val arr = JSONArray(sp.getString(KEY, "[]") ?: "[]")
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            Ride(
                startedAt = o.optLong("s"),
                endedAt = if (o.isNull("e")) null else o.optLong("e"),
                distanceKm = o.optDouble("d", 0.0),
                stats = RideStats(
                    topSpeedKmh = o.optInt("ts", 0),
                    runsSec = o.optJSONArray("r")?.let { a ->
                        (0 until a.length()).map { a.optDouble(it) }
                    } ?: emptyList(),
                    closedMs = o.optLong("tc", 0),
                    moderateMs = o.optLong("tm", 0),
                    hardMs = o.optLong("th", 0),
                ),
            )
        }
    }.getOrDefault(emptyList())

    private fun persist(list: List<Ride>) {
        val arr = JSONArray()
        list.take(MAX_RIDES).forEach { r ->
            arr.put(
                JSONObject()
                    .put("s", r.startedAt)
                    .put("e", r.endedAt ?: JSONObject.NULL)
                    .put("d", r.distanceKm)
                    .put("ts", r.stats.topSpeedKmh)
                    .put("r", JSONArray(r.stats.runsSec))
                    .put("tc", r.stats.closedMs)
                    .put("tm", r.stats.moderateMs)
                    .put("th", r.stats.hardMs),
            )
        }
        sp.edit().putString(KEY, arr.toString()).apply()
        // Keep the in-memory view in step with what was persisted; otherwise
        // the UI can show more than MAX_RIDES until the next process start.
        _rides.value = list.take(MAX_RIDES)
    }

    /** Opens a ride, finalising one left open by a killed process first. */
    fun start(now: Long = System.currentTimeMillis()) {
        var current = _rides.value
        val open = current.firstOrNull()
        if (open?.inProgress == true) {
            // A process killed mid-ride leaves an in-progress row whose distance
            // was never persisted. If it is recent, keep it; if it is stale,
            // close it so the next link gets a fresh open ride instead of
            // overwriting it with its own, unrelated odometer delta.
            if (now - open.startedAt < STALE_OPEN_RIDE_MS) {
                if (retainedRideStart != open.startedAt) {
                    retainedBaseKm = open.distanceKm
                    retainedRideStart = open.startedAt
                }
                // Keep the ride's stats; the run baseline restarts on this link.
                live = open.stats.copy(lastRunRaw = null, lastAtMs = 0)
                return
            }
            current = listOf(open.copy(endedAt = now)) + current.drop(1)
            persist(current)
        }
        retainedBaseKm = 0.0
        retainedRideStart = null
        live = RideStats()
        persist(listOf(Ride(now, null, 0.0)) + _rides.value)
    }

    /**
     * Records progress on the open ride.
     *
     * Updates the in-memory value only; the row is written on [finish] or the
     * next [start]. Persisting on every odometer frame would be a disk write at
     * telemetry rate, which the log must never be the reason for.
     */
    fun update(distanceKm: Double) {
        val current = _rides.value
        val open = current.firstOrNull() ?: return
        if (!open.inProgress || distanceKm < 0) return
        // distanceKm is this link's delta; a retained ride adds its earlier
        // recorded distance back on top (see retainedBaseKm).
        val effectiveKm = retainedBaseKm + distanceKm
        // The UI shows tenths of a kilometre. Publishing a new list on every
        // telemetry frame made the whole More screen recompose once a second.
        if ((effectiveKm * 10).toLong() == (open.distanceKm * 10).toLong()) return
        _rides.value = listOf(open.copy(distanceKm = effectiveKm, stats = live)) + current.drop(1)
    }

    /**
     * Records one `0x10` sample against the open ride: top speed, 0-60 runs
     * and throttle time. Publishes at once when top speed or a run changes,
     * otherwise at most every five seconds.
     */
    fun sample(
        speedKmh: Int?,
        throttleRaw: Int?,
        runRaw: Int?,
        now: Long = System.currentTimeMillis(),
    ) {
        val current = _rides.value
        val open = current.firstOrNull() ?: return
        if (!open.inProgress) return
        val next = live.onSample(speedKmh, throttleRaw, runRaw, now)
        val notable = next.topSpeedKmh != live.topSpeedKmh || next.runsSec.size != live.runsSec.size
        live = next
        if (notable || now - lastPublishAt >= PUBLISH_EVERY_MS) {
            lastPublishAt = now
            _rides.value = listOf(open.copy(stats = live)) + current.drop(1)
        }
    }

    /** Closes the open ride and folds it into the running totals. */
    fun finish(now: Long = System.currentTimeMillis()) {
        val current = _rides.value
        val open = current.firstOrNull()?.let { it.copy(stats = if (it.inProgress) live else it.stats) }
            ?: return
        if (!open.inProgress) return
        // A BLE flap that produced only a few metres is not a ride; recording
        // it as "0.0 km" polluted the history and the totals.
        if (open.distanceKm < MIN_RIDE_DISTANCE_KM) {
            retainedBaseKm = 0.0
            retainedRideStart = null
            persist(current.drop(1))
            return
        }
        retainedBaseKm = 0.0
        retainedRideStart = null
        sp.edit()
            .putInt(KEY_TOTAL, totalRides + 1)
            .putString(KEY_DIST, (totalDistanceKm + open.distanceKm).toString())
            .apply()
        persist(listOf(open.copy(endedAt = now)) + current.drop(1))
    }

    companion object {
        private const val KEY = "ride_log"
        private const val KEY_TOTAL = "ride_total_count"
        private const val KEY_DIST = "ride_total_distance"
        private const val MAX_RIDES = 100
        private const val MIN_RIDE_DISTANCE_KM = 0.1
        private const val PUBLISH_EVERY_MS = 5_000L

        /** An open ride older than this belongs to a process that died. */
        private const val STALE_OPEN_RIDE_MS = 6 * 60 * 60 * 1000L
    }
}
