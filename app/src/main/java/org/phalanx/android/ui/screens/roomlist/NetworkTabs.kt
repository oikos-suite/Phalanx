package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.edgeFade
import org.phalanx.android.ui.theme.tabular

/**
 * Where the rooms come from, as tabs under the title: All, Matrix, then each network, busiest
 * first. Each says how many unread messages wait in it, so a quiet network needs no visit. The
 * tabs sit in one track and a single pill slides and stretches from the old tab to the new one,
 * so a switch reads as one motion rather than two tabs changing colour.
 */
@Composable
internal fun NetworkTabs(sources: List<SourceCount>, selected: RoomSource, onSelect: (RoomSource) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val index = sources.indexOfFirst { it.source == selected }
    // Where the selected tab sits in the row, read from the list's layout so scrolling keeps up.
    val placed by remember(index) {
        derivedStateOf {
            val info = listState.layoutInfo
            info.visibleItemsInfo.firstOrNull { it.index == index }
                ?.let { (it.offset - info.viewportStartOffset).toFloat() to it.size.toFloat() }
        }
    }
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val pillX by animateFloatAsState(placed?.first ?: 0f, spatial)
    val pillWidth by animateFloatAsState(placed?.second ?: 0f, spatial)
    val pill = colors.primary
    val haptics = LocalHapticFeedback.current
    // A few networks share the whole track when they all fit, each in proportion to its name and
    // count; otherwise, or when there are more, they scroll at their own widths, never squeezed.
    BoxWithConstraints {
        val shares = if (sources.size <= EVEN_TABS) rememberTabShares(sources, maxWidth - TrackMargin * 2) else null
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = TrackInset),
            modifier = Modifier
                .padding(horizontal = TrackMargin, vertical = 4.dp)
                .height(TrackHeight)
                .clip(CircleShape)
                .background(colors.surfaceContainerHigh)
                .drawBehind {
                    if (placed == null || pillWidth <= 0f) return@drawBehind
                    val height = size.height - TrackInset.toPx() * 2
                    drawRoundRect(
                        color = pill,
                        topLeft = Offset(pillX, TrackInset.toPx()),
                        size = Size(pillWidth, height),
                        cornerRadius = CornerRadius(height / 2)
                    )
                }
                .edgeFade(listState)
        ) {
            itemsIndexed(sources, key = { _, count -> count.source.toString() }) { position, count ->
                NetworkTab(
                    count,
                    count.source == selected,
                    shares?.let { Modifier.fillParentMaxWidth(it[position]) } ?: Modifier
                ) {
                    if (count.source != selected) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSelect(count.source)
                }
            }
        }
    }
}

@Composable
private fun NetworkTab(count: SourceCount, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val content by animateColorAsState(
        if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
        MaterialTheme.motionScheme.defaultEffectsSpec()
    )
    val label = stringResource(tabLabel(count.source))
    val unread = count.unread.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val description = if (unread > 0) {
        label + ", " + pluralStringResource(R.plurals.roomlist_unread, unread, unread)
    } else {
        label
    }
    // Transparent: the sliding pill behind the row is what marks the selected tab.
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Transparent,
        contentColor = content,
        modifier = modifier
            .height(TrackHeight - TrackInset * 2)
            .semantics(mergeDescendants = true) {
                role = Role.Tab
                selected = isSelected
                contentDescription = description
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            // The whole tab, so the label sits in its middle when the tabs share the track.
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            if (unread > 0) TabCount(unread, isSelected)
        }
    }
}

private val TrackHeight = 48.dp
private val TrackMargin = 16.dp
private val TrackInset = 4.dp
private const val EVEN_TABS = 4

@Composable
private fun TabCount(unread: Int, isSelected: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = if (isSelected) colors.onPrimary else colors.surfaceContainerHighest,
        contentColor = if (isSelected) colors.primary else colors.onSurface
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.defaultMinSize(minWidth = 20.dp, minHeight = 20.dp).padding(horizontal = 8.dp)
        ) {
            Text(
                text = countText(unread),
                style = MaterialTheme.typography.labelSmall.tabular(),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
