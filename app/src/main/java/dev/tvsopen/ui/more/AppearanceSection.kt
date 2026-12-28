package dev.tvsopen.ui.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.tvsopen.R
import dev.tvsopen.ui.SectionLabel
import dev.tvsopen.ui.theme.NtorqEdition
import dev.tvsopen.ui.theme.NtorqPalette
import dev.tvsopen.ui.theme.ThemeMode
import dev.tvsopen.ui.theme.ThemePrefs

/** Theme mode, Ntorq colourway picker, and the cluster greeting. */
internal fun LazyListScope.appearanceSection(
    riderName: String?,
    onRiderNameChange: (String?) -> Unit,
) {
    item { SectionLabel(stringResource(R.string.more_section_appearance)) }
    item { AppearanceCard() }
    item { NtorqPaletteCard() }
    item { RiderNameCard(name = riderName, onNameChange = onRiderNameChange) }
}

/**
 * Surface brightness selector: Auto, Light, Dark, and Deep Black (AMOLED).
 * Laid out as a 2x2 grid of expressive tonal tiles so all four modes remain
 * legible at any font scale without truncating "Deep Black".
 */
@Composable
internal fun AppearanceCard(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val current = ThemePrefs.mode
    val rows = ThemeMode.entries.chunked(2)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "Theme mode",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            rows.forEach { pair ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pair.forEach { mode ->
                        ThemeModeTile(
                            mode = mode,
                            selected = current == mode,
                            onClick = { ThemePrefs.set(ctx, mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeModeTile(
    mode: ThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) scheme.primary else scheme.outlineVariant,
        ),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = mode.icon(),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (selected) scheme.primary else scheme.onSurfaceVariant,
            )
            Text(
                text = mode.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun ThemeMode.icon(): ImageVector = when (this) {
    ThemeMode.AUTO -> Icons.Filled.BrightnessAuto
    ThemeMode.LIGHT -> Icons.Filled.LightMode
    ThemeMode.DARK -> Icons.Filled.DarkMode
    ThemeMode.DEEP_BLACK -> Icons.Filled.Contrast
}

/**
 * Expressive colourway picker covering every TVS Ntorq colour combination
 * (2018–2026) plus the default Classic Blue palette, filterable by edition.
 */
@Composable
internal fun NtorqPaletteCard(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val current = ThemePrefs.palette
    var selectedEditionName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedEdition = selectedEditionName?.let { name ->
        NtorqEdition.entries.firstOrNull { it.name == name }
    }
    val visiblePalettes = if (selectedEdition == null) {
        NtorqPalette.entries
    } else {
        NtorqPalette.entries.filter { it.edition == selectedEdition }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(vertical = 14.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Ntorq colourway",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        "${current.displayName} · ${current.edition.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DualToneDot(
                    primary = current.primaryColor,
                    accent = current.accentColor,
                    selected = false,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                item(key = "ALL") {
                    FilterChip(
                        selected = selectedEdition == null,
                        onClick = { selectedEditionName = null },
                        label = { Text("All (${NtorqPalette.entries.size})") },
                    )
                }
                items(NtorqEdition.entries, key = { it.name }) { edition ->
                    FilterChip(
                        selected = selectedEdition == edition,
                        onClick = { selectedEditionName = edition.name },
                        label = { Text(edition.label) },
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visiblePalettes, key = { it.name }) { palette ->
                    PaletteSwatchCard(
                        palette = palette,
                        selected = current == palette,
                        onClick = { ThemePrefs.setPalette(ctx, palette) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PaletteSwatchCard(
    palette: NtorqPalette,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.width(116.dp),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) scheme.primary else scheme.outlineVariant,
        ),
    ) {
        Column(
            Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DualToneDot(
                primary = palette.primaryColor,
                accent = palette.accentColor,
                selected = selected,
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = palette.displayName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = palette.edition.label,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DualToneDot(
    primary: Color,
    accent: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.matchParentSize(),
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Canvas(Modifier.matchParentSize()) {
                drawArc(
                    color = primary,
                    startAngle = 135f,
                    sweepAngle = 180f,
                    useCenter = true,
                )
                drawArc(
                    color = accent,
                    startAngle = 315f,
                    sweepAngle = 180f,
                    useCenter = true,
                )
            }
        }
        if (selected) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}
