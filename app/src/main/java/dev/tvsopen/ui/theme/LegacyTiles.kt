// Bridge for Home and Overview until they move to ui/components.

package dev.tvsopen.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

data class TilePalette(
    val largeLeft: Color,
    val largeRight: Color,
    val neutral: Color,
    val accent: Color,
    val connected: Color,
)

object LocalTilePalette {
    val current: TilePalette
        @Composable get() = MaterialTheme.colorScheme.surfaceBright.let {
            TilePalette(it, it, it, it, ConnectedGreen)
        }
}

val NumberStyle = TextStyle().tabular()
