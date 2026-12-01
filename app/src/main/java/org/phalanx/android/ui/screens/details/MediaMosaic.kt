package org.phalanx.android.ui.screens.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.phalanx.android.data.model.TimelineEntry

/**
 * The newest photos and videos in rows of three. Tiles are cut tight and only the grid's own four
 * corners are round, so it reads as one shape cut into tiles.
 */
@Composable
internal fun MediaMosaic(items: List<TimelineEntry.Message>, onOpen: (TimelineEntry.Message) -> Unit) {
    if (items.isEmpty()) return
    val gap = Arrangement.spacedBy(GAP)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val cell = (maxWidth - GAP * (COLUMNS - 1)) / COLUMNS
        val rows = items.chunked(COLUMNS)
        Column(verticalArrangement = gap) {
            rows.forEachIndexed { r, row ->
                Row(horizontalArrangement = gap) {
                    row.forEachIndexed { c, item ->
                        val first = r == 0
                        val last = r == rows.lastIndex
                        val shape = RoundedCornerShape(
                            topStart = corner(first && c == 0),
                            topEnd = corner(first && c == COLUMNS - 1),
                            bottomStart = corner(last && c == 0),
                            bottomEnd = corner(last && c == row.lastIndex)
                        )
                        MediaTile(item, Modifier.size(cell), onOpen, shape)
                    }
                }
            }
        }
    }
}

private fun corner(outer: Boolean): Dp = if (outer) OUTER else INNER

private const val COLUMNS = 3
private val GAP = 4.dp
private val OUTER = 16.dp
private val INNER = 4.dp
