package dev.tvsopen.ui.more

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.tvsopen.R
import dev.tvsopen.ui.SectionLabel
import dev.tvsopen.ui.components.CardGroup
import dev.tvsopen.ui.components.CardPadding
import dev.tvsopen.ui.theme.ThemeMode
import dev.tvsopen.ui.theme.ThemePrefs

/** Theme picker and the cluster greeting. */
internal fun LazyListScope.appearanceSection(
    riderName: String?,
    onRiderNameChange: (String?) -> Unit,
) {
    item { SectionLabel(stringResource(R.string.more_section_appearance)) }
    item {
        CardGroup {
            card { ThemePicker() }
            card { RiderNameEditor(name = riderName, onNameChange = onRiderNameChange) }
        }
    }
}

/**
 * Light / Dark / Auto.
 *
 * A segmented row rather than a switch: the middle option is "follow the
 * system", and a boolean cannot express three states without lying about one
 * of them.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemePicker() {
    val ctx = LocalContext.current
    val current = ThemePrefs.mode

    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(CardPadding)) {
        ThemeMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = current == mode,
                onClick = { ThemePrefs.set(ctx, mode) },
                shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                // The default fill is `surface`, a hole in the card in dark mode.
                colors = SegmentedButtonDefaults.colors(inactiveContainerColor = Color.Transparent),
                label = { Text(mode.label) },
            )
        }
    }
}
