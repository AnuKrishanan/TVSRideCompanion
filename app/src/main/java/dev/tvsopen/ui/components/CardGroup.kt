// Grouped cards: related rows joined into one block, the outer corners large
// and the corners between rows small, the way Android's own settings read.

package dev.tvsopen.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Gap between the cards of one group. */
val GroupGap = 2.dp

/** Corner radius where two cards of a group meet. */
private val InnerCorner = CornerSize(6.dp)

/** The outline of card [index] out of [count] in a vertical group. */
fun CornerBasedShape.inGroup(index: Int, count: Int): Shape {
    val first = index == 0
    val last = index == count - 1
    return copy(
        topStart = if (first) topStart else InnerCorner,
        topEnd = if (first) topEnd else InnerCorner,
        bottomStart = if (last) bottomStart else InnerCorner,
        bottomEnd = if (last) bottomEnd else InnerCorner,
    )
}

/**
 * The one card surface. Borderless: it separates from the canvas by tone.
 *
 * [onClick] makes the whole card the target; leave it null for a card that
 * only holds controls.
 */
@Composable
fun TonalCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = MaterialTheme.shapes.large,
    color: Color = MaterialTheme.colorScheme.surfaceBright,
    contentColor: Color = contentColorFor(color),
    content: @Composable () -> Unit,
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = color,
            contentColor = contentColor,
            content = content,
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = color,
            contentColor = contentColor,
            content = content,
        )
    }
}

/** Collects the cards of a [CardGroup]. */
class CardGroupScope internal constructor() {
    internal val cards = mutableListOf<GroupCard>()

    /** Adds one card. The content supplies its own padding. */
    fun card(onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
        cards += GroupCard(onClick, content)
    }
}

internal class GroupCard(val onClick: (() -> Unit)?, val content: @Composable () -> Unit)

/** A vertical run of [TonalCard]s that reads as one block. */
@Composable
fun CardGroup(modifier: Modifier = Modifier, build: CardGroupScope.() -> Unit) {
    val cards = CardGroupScope().apply(build).cards
    val shape = MaterialTheme.shapes.large
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(GroupGap)) {
        cards.forEachIndexed { index, card ->
            TonalCard(
                onClick = card.onClick,
                shape = shape.inGroup(index, cards.size),
                content = card.content,
            )
        }
    }
}
