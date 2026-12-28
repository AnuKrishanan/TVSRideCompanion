package dev.tvsopen.ui.more

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.tvsopen.R
import dev.tvsopen.session.Ride
import dev.tvsopen.session.Session
import dev.tvsopen.ui.SectionLabel
import dev.tvsopen.ui.components.CardGroup
import dev.tvsopen.ui.components.CardPadding
import dev.tvsopen.ui.components.SettingsInfo
import dev.tvsopen.ui.components.SettingsRow
import dev.tvsopen.ui.theme.tabular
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
    CardGroup(modifier) {
        card {
            SettingsInfo(
                title = stringResource(
                    R.string.more_rides_summary,
                    totalRides,
                    String.format(Locale.US, "%.1f", totalDistanceKm),
                ),
                body = stringResource(R.string.more_rides_body),
                icon = Icons.Filled.Route,
            )
        }
        if (rides.isEmpty()) {
            card {
                Text(
                    stringResource(R.string.more_rides_empty),
                    Modifier.padding(CardPadding),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        rides.take(MAX_RIDES).forEach { ride ->
            card { RideRow(ride, formatter.format(Date(ride.startedAt))) }
        }
    }
}

/** How many recent rides are listed. */
private const val MAX_RIDES = 5

@Composable
private fun RideRow(ride: Ride, whenText: String) {
    SettingsRow(
        title = whenText,
        subtitle = stringResource(
            if (ride.inProgress) R.string.more_ride_in_progress else R.string.more_ride_minutes,
            ride.durationMinutes(),
        ),
    ) {
        Text(
            stringResource(
                R.string.more_ride_distance,
                String.format(Locale.US, "%.1f", ride.distanceKm),
            ),
            style = MaterialTheme.typography.titleMedium.tabular(),
        )
    }
}
