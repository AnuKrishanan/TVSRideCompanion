package dev.tvsopen.ui

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.tvsopen.session.FillState
import dev.tvsopen.session.afterFill
import java.util.Locale

private const val PREFS = "full_tank"
private const val KEY_ODOMETER = "odometer"
private const val KEY_KMPL = "kmpl"

private fun load(context: Context): FillState {
    val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    return FillState(
        sp.getString(KEY_ODOMETER, null)?.toDoubleOrNull(),
        sp.getString(KEY_KMPL, null)?.toDoubleOrNull(),
    )
}

private fun save(context: Context, state: FillState) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        .putString(KEY_ODOMETER, state.odometerKm?.toString())
        .putString(KEY_KMPL, state.kmpl?.toString())
        .apply()
}

/** Accepts a comma as the decimal mark too. */
private fun parse(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

@Composable
internal fun FullTankCard(currentOdometerKm: Double?) {
    val context = LocalContext.current
    var state by remember { mutableStateOf(load(context)) }
    // Null until the rider types, so the field follows the live odometer.
    var typedOdometer by rememberSaveable { mutableStateOf<String?>(null) }
    var litres by rememberSaveable { mutableStateOf("") }
    var rejected by rememberSaveable { mutableStateOf(false) }
    val odometer = typedOdometer
        ?: currentOdometerKm?.let { String.format(Locale.US, "%.1f", it) }.orEmpty()
    val numberKeys = KeyboardOptions(keyboardType = KeyboardType.Decimal)

    Column(Modifier.fillMaxWidth()) {
        Text(
            state.kmpl?.let { String.format(Locale.US, "%.1f kmpl", it) } ?: "—",
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            state.odometerKm
                ?.let { String.format(Locale.US, "Last full tank at %.1f km", it) }
                ?: "Fill the tank to full, then save the odometer to start",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = odometer,
            onValueChange = { typedOdometer = it; rejected = false },
            label = { Text("Odometer (km)") },
            singleLine = true,
            keyboardOptions = numberKeys,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.odometerKm != null) {
            OutlinedTextField(
                value = litres,
                onValueChange = { litres = it; rejected = false },
                label = { Text("Litres to fill it full") },
                singleLine = true,
                keyboardOptions = numberKeys,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (rejected) {
            Text(
                "Check the numbers: the odometer must be higher than last time",
                color = MaterialTheme.colorScheme.error,
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val next = parse(odometer)?.let { state.afterFill(it, parse(litres)) }
                if (next == null) {
                    rejected = true
                } else {
                    state = next
                    save(context, next)
                    typedOdometer = null
                    litres = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Save full-tank fill") }
        if (state.odometerKm != null) {
            TextButton(
                onClick = {
                    state = FillState()
                    save(context, state)
                    rejected = false
                },
            ) { Text("Start over") }
        }
    }
}
