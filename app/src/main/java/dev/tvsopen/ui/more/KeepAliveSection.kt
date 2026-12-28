package dev.tvsopen.ui.more

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.tvsopen.R
import dev.tvsopen.prefs.RidePrefs
import dev.tvsopen.ui.SectionLabel
import dev.tvsopen.ui.components.CardGroup
import dev.tvsopen.ui.components.SettingsInfo
import dev.tvsopen.ui.components.SettingsRow
import dev.tvsopen.ui.theme.AppSwitch
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** "Keep the connection alive": the Doze exemption card. */
internal fun LazyListScope.keepAliveSection(prefs: RidePrefs) {
    item { SectionLabel(stringResource(R.string.more_section_keep_alive)) }
    item { DozeCard(prefs) }
}

/**
 * Doze exemption.
 *
 * This is the difference between a working app and one that dies mid-ride. Doze
 * suspends the GATT client within minutes of the screen going off, the
 * presence packet stops, and the cluster drops the link. The working Jupiter
 * companion asks for the same exemption.
 *
 * Android has no runtime dialog for this one — it is granted in system settings
 * or via the request intent — so the card states the state plainly and links
 * out, rather than pretending a button can do it.
 */
@Composable
internal fun DozeCard(prefs: RidePrefs, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var exempt by remember { mutableStateOf(isDozeExempt(ctx)) }

    // Re-read on every resume, not once. The grant happens in system settings,
    // so `remember` alone kept reporting "not exempt" until the process died.
    LifecycleResumeEffect(Unit) {
        exempt = isDozeExempt(ctx)
        onPauseOrDispose { }
    }

    CardGroup(modifier) {
        card {
            SettingsInfo(
                title = if (exempt) stringResource(R.string.more_doze_exempt)
                else stringResource(R.string.more_doze_not_exempt),
                body = stringResource(R.string.more_doze_body),
                icon = Icons.Filled.BatteryChargingFull,
                actions = if (exempt) null else {
                    {
                        FilledTonalButton(onClick = {
                            runCatching {
                                ctx.startActivity(
                                    Intent(
                                        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                        Uri.parse("package:${ctx.packageName}"),
                                    ),
                                )
                            }.onFailure {
                                runCatching {
                                    ctx.startActivity(
                                        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
                                    )
                                }.onFailure {
                                    Toast.makeText(ctx, "Couldn't open battery settings", Toast.LENGTH_SHORT)
                                        .show()
                                }
                            }
                            // Re-read after the settings round-trip.
                            scope.launch {
                                delay(1500)
                                exempt = isDozeExempt(ctx)
                            }
                        }) { Text(stringResource(R.string.more_doze_open_settings)) }
                    }
                },
            )
        }
        card {
            val resumeOnBoot by prefs.resumeOnBootFlow.collectAsStateWithLifecycle()
            SettingsRow(
                title = stringResource(R.string.more_resume_on_boot),
                subtitle = null,
                icon = Icons.Filled.RestartAlt,
            ) {
                AppSwitch(
                    checked = resumeOnBoot,
                    onCheckedChange = { prefs.updateResumeOnBoot(it) },
                )
            }
        }
    }
}

/** True when this package is on the battery-optimisation allowlist. */
private fun isDozeExempt(ctx: Context): Boolean {
    val pm = ctx.getSystemService(android.os.PowerManager::class.java) ?: return false
    return runCatching { pm.isIgnoringBatteryOptimizations(ctx.packageName) }
        .getOrDefault(false)
}
