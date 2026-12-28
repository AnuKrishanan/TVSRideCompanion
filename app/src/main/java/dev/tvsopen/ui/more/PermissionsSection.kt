package dev.tvsopen.ui.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.tvsopen.R
import dev.tvsopen.nav.MapsNotificationListener
import dev.tvsopen.prefs.RidePrefs
import dev.tvsopen.ui.SectionLabel
import dev.tvsopen.ui.components.CardGroup
import dev.tvsopen.ui.components.CardPadding
import dev.tvsopen.ui.components.IconBadge

/** Notification access, and which extra apps count as navigation sources. */
internal fun LazyListScope.permissionsSection(
    prefs: RidePrefs,
    notificationAccessGranted: Boolean,
    onOpenNotificationAccess: () -> Unit,
) {
    item { SectionLabel(stringResource(R.string.more_section_permissions)) }
    item {
        CardGroup {
            card {
                NotificationAccess(
                    granted = notificationAccessGranted,
                    onOpenNotificationAccess = onOpenNotificationAccess,
                )
            }
            card {
                ExtraPackageRow(
                    title = stringResource(R.string.more_extra_maps_title),
                    description = stringResource(R.string.more_extra_maps_body),
                    hints = MAPS_HINTS,
                    load = { prefs.extraMapsPackages },
                    save = { prefs.extraMapsPackages = it },
                )
            }
        }
    }
}

/** Package-name fragments that suggest a navigation app. */
private val MAPS_HINTS = listOf("map", "nav", "waze", "osm", "here", "tomtom", "route")

@Composable
private fun NotificationAccess(granted: Boolean, onOpenNotificationAccess: () -> Unit) {
    val readerBound by MapsNotificationListener.bound.collectAsStateWithLifecycle()
    Row(Modifier.padding(CardPadding)) {
        IconBadge(Icons.Filled.NotificationsActive)
        Spacer(Modifier.width(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (granted)
                    if (readerBound) stringResource(R.string.more_notif_access_receiving)
                    else stringResource(R.string.more_notif_access_unbound)
                else
                    stringResource(R.string.more_notif_access_required),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (!granted) {
                Button(onClick = onOpenNotificationAccess) {
                    Text(stringResource(R.string.more_notif_access_open))
                }
            }
        }
    }
}
