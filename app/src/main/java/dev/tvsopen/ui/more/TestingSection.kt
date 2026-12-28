package dev.tvsopen.ui.more

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.tvsopen.R
import dev.tvsopen.prefs.RidePrefs
import dev.tvsopen.protocol.VehicleModel
import dev.tvsopen.ui.HomeCard
import dev.tvsopen.ui.SectionLabel
import dev.tvsopen.ui.SettingSwitchRow
import dev.tvsopen.ui.components.CardGroup
import dev.tvsopen.ui.components.SettingsInfo
import dev.tvsopen.ui.components.TonalCard

/** Keep-screen-on (a testing aid) and the Home card chooser. */
internal fun LazyListScope.testingSection(
    prefs: RidePrefs,
    vehicleModel: VehicleModel,
    keepScreenOn: Boolean,
    onKeepScreenOnChange: (Boolean) -> Unit,
) {
    item { SectionLabel(stringResource(R.string.more_section_testing)) }
    item {
        TonalCard {
            SettingSwitchRow(
                title = stringResource(R.string.more_keep_screen_on_title),
                subtitle = stringResource(R.string.more_keep_screen_on_body),
                checked = keepScreenOn,
                onCheckedChange = onKeepScreenOnChange,
            )
        }
    }
    item { HomeCardsGroup(prefs, vehicleModel, Modifier.padding(top = 12.dp)) }
}

@Composable
private fun HomeCardsGroup(
    prefs: RidePrefs,
    vehicleModel: VehicleModel,
    modifier: Modifier = Modifier,
) {
    // Key on the model: a connection in the background can change it
    // while More is still composed, and the supported set with it.
    var chosen by remember(vehicleModel) {
        mutableStateOf(
            (prefs.homeCardsOverride?.let { HomeCard.fromKeys(it) }
                ?: HomeCard.defaults(vehicleModel))
                intersect HomeCard.supported(vehicleModel),
        )
    }
    CardGroup(modifier) {
        card {
            SettingsInfo(
                title = stringResource(R.string.more_home_cards_title),
                body = stringResource(R.string.more_home_cards_body, vehicleModel.displayName),
            )
        }
        HomeCard.supported(vehicleModel).forEach { card ->
            card {
                SettingSwitchRow(
                    title = card.label,
                    subtitle = null,
                    checked = card in chosen,
                    onCheckedChange = { on ->
                        chosen = if (on) chosen + card else chosen - card
                        prefs.homeCardsOverride = chosen.map { it.key }.toSet()
                    },
                )
            }
        }
    }
}
