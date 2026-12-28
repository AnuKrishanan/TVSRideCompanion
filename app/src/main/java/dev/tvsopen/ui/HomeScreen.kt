package dev.tvsopen.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import dev.tvsopen.ui.theme.AppSwitch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import dev.tvsopen.prefs.RidePrefs
import dev.tvsopen.protocol.VehicleModel
import dev.tvsopen.session.ConnectionSnapshot
import dev.tvsopen.session.HudState
import dev.tvsopen.session.ParkedInfo
import dev.tvsopen.session.Session
import dev.tvsopen.session.Telemetry
import dev.tvsopen.transport.ConnectionState
import dev.tvsopen.transport.label
import dev.tvsopen.ui.components.ButtonContent
import dev.tvsopen.ui.components.CardGroup
import dev.tvsopen.ui.components.CardPadding
import dev.tvsopen.ui.components.IconBadge
import dev.tvsopen.ui.components.SettingsRow
import dev.tvsopen.ui.components.StatusChip
import dev.tvsopen.ui.components.TonalCard
import dev.tvsopen.ui.theme.tabular
import kotlinx.coroutines.delay

/**
 * Dashboard.
 *
 * Card navigation rather than a wall of values: connect, then the two places
 * there is something to read. Mirrors the official TVS app's Ntorq dashboard,
 * minus everything that is cloud-backed (ride history, ride modes, the server
 * "last parked" pin) because this app has no account and no network.
 *
 * Layout shape adapted from `overclock98/JupiterRideCompanion` (CC BY-NC 4.0),
 * with no TVS or Jupiter branding — that project is the Jupiter's companion,
 * this one is unaffiliated and model-universal.
 *
 * Every absent value renders as an em dash. A `0` would be a lie: it would mean
 * the UI had invented a reading rather than reporting that nothing arrived.
 */
@Composable
fun HomeScreen(
    connection: ConnectionSnapshot,
    parked: ParkedInfo?,
    findMyEnabled: Boolean,
    vehicleModel: VehicleModel,
    navMirroring: Boolean,
    rideMode: Boolean,
    onFindMyChange: (Boolean) -> Unit,
    onNavMirrorChange: (Boolean) -> Unit,
    onStartNavigation: () -> Unit,
    onOpenInAppNav: () -> Unit,
    onRideModeChange: (Boolean) -> Unit,
    onOpenOverview: () -> Unit,
    onConnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val connected = connection.state == ConnectionState.CONNECTED
    val ctx = LocalContext.current
    val cardsOverride by remember(ctx) { RidePrefs.load(ctx).homeCardsOverrideFlow }
        .collectAsStateWithLifecycle()
    val visibleCards = HomeCard.supported(vehicleModel).let { supported ->
        val override = cardsOverride
            ?.let { HomeCard.fromKeys(it) }
            ?: HomeCard.defaults(vehicleModel)
        override intersect supported
    }
    fun shows(card: HomeCard) = card in visibleCards

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Header(connection, connected)

        // Collected in this small section, not in MainActivity: the HUD is
        // updated per navigation step, and a root collection recomposed every
        // tab on each step even while the rider was reading the Log tab.
        HudNavigationSection()

        if (shows(HomeCard.SHORTCUTS)) {
            SectionLabel("Your scooter")
            // Card navigation rather than a value grid, mirroring the official
            // app's dashboard. Values live on the Overview tab.
            Row(horizontalArrangement = Arrangement.spacedBy(CardGap)) {
                NavCard(Modifier.weight(1f), Icons.Filled.Speed, "Overview", onOpenOverview)
                NavCard(Modifier.weight(1f), Icons.Filled.Place, "Last parked") {
                    // No fallback destination: Overview has no parked-spot
                    // section, so landing there promised information that
                    // isn't shown. Say so where the rider already is (the
                    // Last Parked card below carries the same state).
                    if (!openParkedLocation(ctx, parked)) {
                        Toast.makeText(
                            ctx,
                            "No parked location recorded yet — it is saved when the link drops",
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                }
            }
        }
        if (shows(HomeCard.CONNECT)) {
            Spacer(Modifier.height(CardGap))
            ConnectCard(connected, connection.state.label, onConnect)
        }
        // BootReceiver reads RidePrefs.rideMode to decide whether to re-attach
        // after a reboot; hiding this card does not change that behaviour.
        if (shows(HomeCard.RIDE_MODE)) {
            Spacer(Modifier.height(CardGap))
            RideModeCard(rideMode, onRideModeChange)
        }

        if (shows(HomeCard.MIRROR_NAV) || shows(HomeCard.FIND_MY) || shows(HomeCard.PARKED)) {
            SectionLabel("While riding")
            Column(verticalArrangement = Arrangement.spacedBy(CardGap)) {
                if (shows(HomeCard.MIRROR_NAV)) {
                    MirrorNavCard(navMirroring, onNavMirrorChange, onStartNavigation, onOpenInAppNav)
                }
                if (shows(HomeCard.FIND_MY)) FindMyCard(findMyEnabled, onFindMyChange)
                if (shows(HomeCard.PARKED)) {
                    LastParkedCard(parked) { openParkedLocation(ctx, parked) }
                }
            }
        }

        // Telemetry freshness is the number that actually tells you whether the
        // link is alive. The frame counter belongs in the Log tab, not here.
        if (shows(HomeCard.LINK)) {
            SectionLabel("Link")
            LinkCard()
        }

        Spacer(Modifier.height(28.dp))
    }
}

/** Gap between neighbouring cards on this screen. */
private val CardGap = 12.dp

@Composable
private fun NavCard(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    TonalCard(modifier, onClick = onClick) {
        Column(Modifier.padding(CardPadding)) {
            IconBadge(icon)
            Spacer(Modifier.height(20.dp))
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

/**
 * The connection card.
 *
 * Honest about state: says "Not connected" rather than pretending a scan is
 * running, because there is no scan screen yet and the button reconnects to
 * the last known cluster.
 */
@Composable
private fun ConnectCard(connected: Boolean, stateLabel: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    // The one thing to do on this screen while there is no link, so it takes
    // the accent; once connected it steps back to an ordinary card.
    val container by animateColorAsState(
        if (connected) scheme.surfaceBright else scheme.primaryContainer,
        label = "connect card",
    )
    val content by animateColorAsState(
        if (connected) scheme.onSurface else scheme.onPrimaryContainer,
        label = "connect card content",
    )
    TonalCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = content,
    ) {
        Row(
            Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(Icons.Filled.Bluetooth, container = scheme.primary, tint = scheme.onPrimary)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (connected) "Connected" else "Connect",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    if (connected) "Using Bluetooth" else stateLabel,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun Header(connection: ConnectionSnapshot, connected: Boolean) {
    Column(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 28.dp)) {
        Text("TVSRide", style = MaterialTheme.typography.displaySmall)
        Text(
            connection.model.displayName,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        StatusChip(
            text = if (connected) "Connected" else connection.state.label,
            connected = connected,
        )
    }
}

/**
 * The headline feature, so it sits above the rest of the vehicle cards and
 * reports where instructions are coming from — a user needs to know which maps
 * app the cluster is currently being driven by, and that it is their own app,
 * not a TVS server.
 */
@Composable
private fun MirrorNavCard(
    enabled: Boolean,
    onChange: (Boolean) -> Unit,
    onStartNavigation: () -> Unit,
    onOpenInAppNav: () -> Unit,
) {
    val hud by Session.hud.collectAsStateWithLifecycle()
    CardGroup {
        card {
            SettingsRow(
                icon = Icons.Filled.Navigation,
                title = "Mirror navigation",
                subtitle = when {
                    !enabled -> "Off — turn-by-turn is not being sent"
                    hud.active -> "Live from ${hud.provider ?: "your maps app"}"
                    else -> "On — waiting for a navigation step"
                },
            ) { AppSwitch(checked = enabled, onCheckedChange = onChange) }
        }
        card {
            Column(
                Modifier.padding(CardPadding),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // Start the route in a maps app without leaving the rider to
                // hunt for it on the home screen. This app stays connected and
                // keeps mirroring whatever that app posts while it is in the
                // foreground.
                Button(onClick = onStartNavigation, Modifier.fillMaxWidth()) {
                    ButtonContent(Icons.Filled.Navigation, "Start navigation")
                }
                // Keyless in-app navigation (OSM/OSRM): generates maneuvers on
                // this phone and mirrors them exactly like a provider
                // notification.
                FilledTonalButton(onClick = onOpenInAppNav, Modifier.fillMaxWidth()) {
                    ButtonContent(Icons.Filled.Place, "In-app navigation (OSM)")
                }
            }
        }
    }
}

@Composable
private fun LastParkedCard(parked: ParkedInfo?, onClick: () -> Unit = {}) {
    val tick = rememberTicker()
    val ago = remember(parked, tick) {
        parked?.let { relativeTime(System.currentTimeMillis() - it.atMillis) }
    }
    val clickable = parked?.label?.split(",")?.mapNotNull { it.trim().toDoubleOrNull() }?.size == 2
    ActionCard(
        icon = Icons.Filled.Place,
        title = "Last Parked",
        // Never the raw label: it is the parked lat,lon, and Home is the
        // screen shown at a glance (and in screenshots). The trailing
        // "Xm ago · Ym away" carries the useful information instead;
        // tapping still opens the exact spot in the maps app.
        subtitle = when {
            parked == null -> "Not recorded on this device"
            clickable -> "Tap to open in your maps app"
            else -> "Saved when the link dropped"
        },
        onClick = if (clickable) onClick else null,
        trailing = {
            Text(
                if (ago != null) "$ago ago" else "—",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // Only accent the distance when there is one. A blue em dash reads
            // as a stray fragment rather than as "no data".
            if (parked?.distanceMeters != null) {
                Spacer(Modifier.width(10.dp))
                Text(
                    "${parked.distanceMeters}m away",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
    )
}

private fun openParkedLocation(context: android.content.Context, parked: ParkedInfo?): Boolean {
    val label = parked?.label ?: return false
    val parts = label.split(",").mapNotNull { it.trim().toDoubleOrNull() }
    if (parts.size != 2) return false
    val lat = parts[0]
    val lon = parts[1]
    val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon(Parked scooter)")
    return runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)
}


@Composable
private fun FindMyCard(enabled: Boolean, onChange: (Boolean) -> Unit) {
    ActionCard(
        icon = Icons.Filled.NotificationsActive,
        title = "Find My Scooter",
        subtitle = "Flash lights & sound horn",
        trailing = { AppSwitch(checked = enabled, onCheckedChange = onChange) },
    )
}

@Composable
private fun ActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit,
) {
    TonalCard(onClick = onClick) {
        SettingsRow(title = title, subtitle = subtitle, icon = icon, trailing = trailing)
    }
}

/**
 * A 1 Hz tick so age labels keep advancing while no flow emits. A `remember`
 * keyed only on a timestamp froze "Telemetry live" on screen forever after a
 * link died, because no more frames arrived to change the key.
 *
 * Bound to RESUMED: an infinite LaunchedEffect(Unit) kept ticking in every tab
 * and in the background, invalidating cards the rider was not looking at.
 * repeatOnLifecycle cancels it on pause and restarts it on resume, so the label
 * is still at most one second stale when the screen comes back.
 */
@Composable
private fun rememberTicker(): Long {
    val tick = remember { mutableStateOf(0L) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(1_000)
                tick.value++
            }
        }
    }
    return tick.value
}

/**
 * Telemetry freshness.
 *
 * The single most useful "is this thing actually working" signal. Dashboards
 * fill with values from the last frame received, so without this the screen
 * looks identical whether the link is streaming or died a minute ago.
 */
@Composable
private fun LinkCard() {
    // Collected here, not at the root or in HomeScreen: telemetry is published
    // on every inbound frame, and the freshness label is the only place on
    // Home that needs it.
    val telemetry by Session.telemetry.collectAsStateWithLifecycle()
    val tick = rememberTicker()
    val age = remember(telemetry.lastFrameAt, tick) {
        if (telemetry.lastFrameAt == 0L) null
        else System.currentTimeMillis() - telemetry.lastFrameAt
    }
    TonalCard {
        Text(
            freshnessLabel(age),
            Modifier.padding(20.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * The live turn strip. Collecting inside this section keeps a navigation update
 * from recomposing the rest of Home, and keeps HUD state out of MainActivity.
 */
@Composable
private fun HudNavigationSection() {
    val hud by Session.hud.collectAsStateWithLifecycle()
    if (hud.active) {
        Spacer(Modifier.height(20.dp))
        NavigationStrip(hud)
    }
}

@Composable
private fun NavigationStrip(hud: HudState) {
    TonalCard(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        Column(Modifier.padding(20.dp)) {
            // Both fields are skipped when blank rather than defaulted. Google
            // Maps puts the distance in the title, so the title is legitimately
            // empty once that is moved to the distance row — rendering "?"
            // for it, or an empty line above the street, both look broken.
            hud.instructionTitle?.takeIf { it.isNotBlank() }?.let {
                val arrow = dev.tvsopen.nav.NavShortCodes.uiArrow(hud.pictogramId)
                Text(
                    if (arrow.isNotEmpty()) "$arrow $it" else it,
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            hud.street?.takeIf { it.isNotBlank() }?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            // -1 is the "no distance in the notification" sentinel, so never
            // render it as a figure: it reached the cluster as 0 and the strip
            // used to say "-1 m" while the dash said 0.
            val distance = hud.distanceMeters
            Text(
                if (distance >= 0) "$distance m · ${hud.etaMinutes} min"
                else "${hud.etaMinutes} min to arrival",
                style = MaterialTheme.typography.titleMedium.tabular(),
            )
        }
    }
}

internal fun relativeTime(ms: Long): String {
    val min = (ms / 60_000).toInt().coerceAtLeast(0)
    return when {
        min < 60 -> "${min}m"
        min < 60 * 24 -> "${min / 60}h"
        else -> "${min / (60 * 24)}d"
    }
}

/** Pure freshness label; negative clock skew is treated as "live". */
internal fun freshnessLabel(ageMs: Long?): String = when {
    ageMs == null -> "No telemetry received yet"
    ageMs < 3_000L -> "Telemetry live"
    ageMs < Telemetry.STALE_AFTER_MS -> "Telemetry ${ageMs / 1000}s old"
    else -> "Telemetry stale — ${ageMs / 1000}s since last frame"
}

@Composable
private fun RideModeCard(enabled: Boolean, onChange: (Boolean) -> Unit) {
    ActionCard(
        icon = Icons.AutoMirrored.Filled.DirectionsBike,
        title = "Ride Mode",
        subtitle = if (enabled) "On \u2014 keeps the app active across a reboot"
        else "Off (auto-enables on ride)",
        trailing = {
            // Deliberately NOT gated on `connected`. It used to be, which made
            // it unreachable in the only state a new install can reach — no
            // scooter, and no scan screen yet to find one — and BootReceiver
            // decides the post-reboot resume from RidePrefs.rideMode. A toggle
            // that cannot be flipped cannot set that flag, so the resume path
            // was dead code dressed up as reachable UI.
            AppSwitch(checked = enabled, onCheckedChange = onChange)
        },
    )
}
