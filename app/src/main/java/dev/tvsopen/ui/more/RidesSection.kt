package dev.tvsopen.ui.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.tvsopen.R
import dev.tvsopen.session.Ride
import dev.tvsopen.session.Session
import dev.tvsopen.ui.SectionLabel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Ride totals and the five most recent rides. */
internal fun LazyListScope.ridesSection() {
    item { SectionLabel(stringResource(R.string.more_section_rides)) }
    item {
        // Collected here, not in MainActivity: ride distance changes with
        // telemetry, and hoisting it recomposed the entire More screen.
        val rides by Session.rides.collectAsStateWithLifecycle()
        val totalRides by Session.totalRides.collectAsStateWithLifecycle()
        val totalDistanceKm by Session.totalRideDistanceKm.collectAsStateWithLifecycle()
        RidesCard(rides = rides, totalRides = totalRides, totalDistanceKm = totalDistanceKm)
    }
}

@Composable
internal fun RidesCard(
    rides: List<Ride>,
    totalRides: Int,
    totalDistanceKm: Double,
    modifier: Modifier = Modifier,
) {
    // SimpleDateFormat is not cheap and is not thread-safe to share; one
    // remembered instance per card, not one per row on every recomposition.
    val formatter = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    // Tap a ride to open its breakdown; one open at a time.
    var openRide by rememberSaveable { mutableStateOf<Long?>(null) }
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(
                    R.string.more_rides_summary,
                    totalRides,
                    String.format(Locale.US, "%.1f", totalDistanceKm),
                ),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                stringResource(R.string.more_rides_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (rides.isEmpty()) {
                Text(
                    stringResource(R.string.more_rides_empty),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                rides.take(5).forEach { ride ->
                    val whenText = formatter.format(Date(ride.startedAt))
                    val dist = stringResource(
                        R.string.more_ride_distance,
                        String.format(Locale.US, "%.1f", ride.distanceKm),
                    )
                    val dur = if (ride.inProgress) {
                        stringResource(R.string.more_ride_in_progress, ride.durationMinutes())
                    } else {
                        stringResource(R.string.more_ride_minutes, ride.durationMinutes())
                    }
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            openRide = if (openRide == ride.startedAt) null else ride.startedAt
                        },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                whenText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                dur,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (openRide != ride.startedAt && rideBreakdown(ride).isNotEmpty()) {
                                Text(
                                    "Tap for breakdown",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Text(dist, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (openRide == ride.startedAt) {
                        rideBreakdown(ride).forEach { (label, value) ->
                            Row(
                                Modifier.fillMaxWidth().padding(start = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(value, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** One label and value per line for the open ride; empty when nothing was recorded. */
private fun rideBreakdown(ride: Ride): List<Pair<String, String>> {
    val s = ride.stats
    val rows = mutableListOf<Pair<String, String>>()
    val minutes = ride.durationMinutes()
    if (!ride.inProgress && minutes > 0 && ride.distanceKm > 0) {
        rows += "Average speed" to String.format(Locale.US, "%.0f km/h", ride.distanceKm * 60.0 / minutes)
    }
    if (s.topSpeedKmh > 0) rows += "Top speed" to "${s.topSpeedKmh} km/h"
    if (s.runsSec.isNotEmpty()) {
        val best = s.runsSec.min()
        rows += "0-60 runs" to "${s.runsSec.size}"
        s.runsSec.forEachIndexed { i, t ->
            val mark = if (t == best && s.runsSec.size > 1) "  (best)" else ""
            rows += "  Run ${i + 1}" to String.format(Locale.US, "%.1f s%s", t, mark)
        }
    }
    s.percent(s.closedMs)?.let { rows += "Throttle closed" to "$it%" }
    s.percent(s.moderateMs)?.let { rows += "Throttle mid" to "$it%" }
    s.percent(s.hardMs)?.let { rows += "Throttle hard" to "$it%" }
    return rows
}
