package dev.tvsopen.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dev.tvsopen.ui.theme.tabular

/**
 * A headline reading: label on top, the figure as large as it fits.
 *
 * [value] is shown as given. The caller passes "—" when nothing arrived; a
 * default here would be an invented reading.
 */
@Composable
fun HeroStat(
    icon: ImageVector,
    value: String,
    unit: String,
    label: String,
    container: Color,
    modifier: Modifier = Modifier,
) {
    TonalCard(
        modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = contentColorFor(container),
    ) {
        Column(Modifier.padding(20.dp)) {
            StatLabel(icon, label)
            Spacer(Modifier.height(16.dp))
            Text(
                value,
                style = MaterialTheme.typography.displaySmall.tabular(),
                maxLines = 1,
            )
            // Under the figure, not beside it: a five-digit rpm in half the
            // screen width leaves no room for a unit on the same line.
            Text(unit, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** A secondary reading, sized to sit two to a row. */
@Composable
fun StatTile(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    TonalCard(modifier) {
        Column(Modifier.padding(CardPadding)) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(12.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall.tabular())
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatLabel(icon: ImageVector, label: String) {
    Row {
        Icon(icon, contentDescription = null, Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.titleSmall)
    }
}
