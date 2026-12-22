package org.phalanx.android.ui.screens.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.phalanx.android.data.model.MessageBody

/**
 * Photos and videos in rows of three. Tiles are cut tight and only the grid's own four corners are
 * round, so it reads as one shape cut into tiles.
 */
@Composable
internal fun MediaMosaic(items: List<MessageBody>, onOpen: (index: Int) -> Unit) {
    val rows = items.chunked(COLUMNS)
    Column(verticalArrangement = Arrangement.spacedBy(GAP)) {
        rows.forEachIndexed { r, row ->
            MosaicRow(row, first = r == 0, last = r == rows.lastIndex) { onOpen(r * COLUMNS + it) }
        }
    }
}

/** One row of the mosaic, for a list that lays its rows out lazily; [first] and [last] round its outer corners. */
@Composable
internal fun MosaicRow(row: List<MessageBody>, first: Boolean, last: Boolean, onOpen: (index: Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(GAP)) {
        row.forEachIndexed { c, item ->
            val shape = RoundedCornerShape(
                topStart = corner(first && c == 0),
                topEnd = corner(first && c == COLUMNS - 1),
                bottomStart = corner(last && c == 0),
                bottomEnd = corner(last && c == row.lastIndex)
            )
            MediaTile(item, Modifier.weight(1f), shape) { onOpen(c) }
        }
        repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
    }
}

private fun corner(outer: Boolean): Dp = if (outer) OUTER else INNER

private const val COLUMNS = 3
private val GAP = 4.dp
private val OUTER = 24.dp
private val INNER = 6.dp
