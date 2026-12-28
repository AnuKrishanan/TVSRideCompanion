package dev.tvsopen.ui

import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import dev.tvsopen.ui.components.SettingsRow
import dev.tvsopen.ui.theme.AppSwitch

/**
 * A settings row: title, optional muted subtitle, switch at the end.
 *
 * The whole row is the toggle target, so a tap anywhere on it flips the
 * switch and TalkBack reads title, subtitle and state as one "Switch" node.
 * The switch itself is display-only; it keeps its own touch-target box (see
 * [AppSwitch]).
 */
@Composable
fun SettingSwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    SettingsRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        modifier = modifier.toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = onCheckedChange,
        ),
    ) {
        AppSwitch(checked = checked, onCheckedChange = null)
    }
}
