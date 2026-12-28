package dev.tvsopen.ui.more

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.tvsopen.R
import dev.tvsopen.ui.components.CardGroup
import dev.tvsopen.ui.components.SettingsInfo

/** Privacy explainer, the app card, Help, and Exit. No section header. */
internal fun LazyListScope.aboutSection(onExit: () -> Unit, onOpenIntro: () -> Unit) {
    item {
        CardGroup(Modifier.padding(top = 12.dp)) {
            card { Privacy() }
            card { Brand() }
            card {
                SettingsInfo(
                    title = stringResource(R.string.more_help_title),
                    body = stringResource(R.string.more_help_body),
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                ) {
                    FilledTonalButton(onClick = onOpenIntro) {
                        Text(stringResource(R.string.more_help_open))
                    }
                }
            }
            card {
                SettingsInfo(
                    title = stringResource(R.string.more_exit_title),
                    body = stringResource(R.string.more_exit_body),
                    icon = Icons.Filled.PowerSettingsNew,
                ) {
                    FilledTonalButton(onClick = onExit) {
                        Text(stringResource(R.string.more_exit_button))
                    }
                }
            }
        }
    }
}

@Composable
private fun Privacy() {
    var showAbout by remember { mutableStateOf(false) }
    SettingsInfo(
        title = stringResource(R.string.more_about_title),
        body = stringResource(R.string.more_about_summary),
        icon = Icons.Filled.Lock,
    ) {
        FilledTonalButton(onClick = { showAbout = true }) {
            Text(stringResource(R.string.more_about_read))
        }
    }
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text(stringResource(R.string.more_about_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        stringResource(R.string.more_about_ble),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.more_about_network),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.more_about_names),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        stringResource(R.string.more_about_logs),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text(stringResource(R.string.more_about_close))
                }
            },
        )
    }
}

@Composable
private fun Brand() {
    SettingsInfo(
        title = stringResource(R.string.more_brand_name),
        body = stringResource(R.string.more_brand_tagline),
        icon = Icons.Filled.Science,
    )
}
