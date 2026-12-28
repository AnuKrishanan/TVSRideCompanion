package dev.tvsopen.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp

/** Shorter than the Material default, whose top row is kept for icons these tabs lack. */
private val ExpandedHeight = 120.dp

/**
 * A tab with a large title that collapses as [content] scrolls.
 *
 * The insets are zero because the app shell's Scaffold has already applied
 * them to everything inside it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LargeTitleScreen(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val canvas = MaterialTheme.colorScheme.background
    Column(modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection)) {
        LargeTopAppBar(
            title = { Text(title) },
            expandedHeight = ExpandedHeight,
            windowInsets = WindowInsets(0),
            colors = TopAppBarDefaults.largeTopAppBarColors(
                containerColor = canvas,
                scrolledContainerColor = canvas,
            ),
            scrollBehavior = behavior,
        )
        content()
    }
}
