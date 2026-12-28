package dev.tvsopen.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Padding inside every card, so rows and free-form content line up. */
val CardPadding = 16.dp

private val RowMinHeight = 72.dp
private val TitleOnlyMinHeight = 56.dp
private val BadgeSize = 40.dp
private val BadgeIconSize = 22.dp

/** A decorative icon in a tonal circle. The text beside it carries the meaning. */
@Composable
fun IconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.secondaryContainer,
    tint: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Box(
        modifier.size(BadgeSize).background(container, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, Modifier.size(BadgeIconSize), tint = tint)
    }
}

/** Icon, title, muted subtitle and an optional trailing control. */
@Composable
fun SettingsRow(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = if (subtitle == null) TitleOnlyMinHeight else RowMinHeight)
            .padding(horizontal = CardPadding, vertical = if (subtitle == null) 8.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            IconBadge(icon)
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = subtitleColor)
            }
        }
        trailing()
    }
}

/**
 * A row that explains something and, below the text, offers its [actions].
 * For settings whose control is a button rather than a switch.
 */
@Composable
fun SettingsInfo(
    title: String,
    body: String?,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    actions: (@Composable () -> Unit)? = null,
) {
    Row(modifier.fillMaxWidth().padding(CardPadding)) {
        if (icon != null) {
            IconBadge(icon)
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (body != null) {
                Text(
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            actions?.let {
                Spacer(Modifier.size(4.dp))
                it()
            }
        }
    }
}

/** Icon and label for the inside of a button; the label names the action. */
@Composable
fun ButtonContent(icon: ImageVector, label: String) {
    Icon(icon, contentDescription = null, Modifier.size(18.dp), tint = LocalContentColor.current)
    Spacer(Modifier.width(8.dp))
    Text(label)
}
