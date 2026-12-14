package org.phalanx.android.ui.screens.roomlist

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.theme.tabular

/** A tab's padding on both sides, plus the gap between its name and its count. */
private val TabRoom = 24.dp
private val CountGap = 8.dp
private val CountMinWidth = 20.dp
private val CountPadding = 12.dp
private const val MAX_COUNT = 99

@StringRes
internal fun tabLabel(source: RoomSource): Int =
    if (source == RoomSource.All) R.string.roomlist_filter_all else source.label

internal fun countText(unread: Int): String = if (unread > MAX_COUNT) "$MAX_COUNT+" else unread.toString()

/**
 * The part of the track each tab takes when the tabs share it: in proportion to what each one
 * holds, measured in its own type, so "WhatsApp" and its count get the room that "Toutes" does not
 * need, and the track is still filled edge to edge.
 */
@Composable
internal fun rememberTabShares(sources: List<SourceCount>): List<Float> {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val name = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
    val number = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold)
    val labels = sources.map { stringResource(tabLabel(it.source)) }
    return remember(labels, sources, name, number, density) {
        val widths = sources.mapIndexed { index, count ->
            val unread = count.unread.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
            var width = measurer.measure(labels[index], name).size.width + with(density) { TabRoom.toPx() }
            if (unread > 0) {
                val digits = measurer.measure(countText(unread), number).size.width + with(density) {
                    CountPadding.toPx()
                }
                width += with(density) { CountGap.toPx() + maxOf(CountMinWidth.toPx(), digits) }
            }
            width
        }
        val total = widths.sum()
        widths.map { it / total }
    }
}
