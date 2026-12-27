package org.phalanx.android.ui.screens.roomlist

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.GlassSurface
import org.phalanx.android.ui.components.LocalPageGlass
import org.phalanx.android.ui.components.edgeFade
import org.phalanx.android.ui.components.hapticSelectable
import org.phalanx.android.ui.theme.Elevation
import org.phalanx.android.ui.theme.raised

/**
 * Where the chats come from, as one floating bar: all of them, Matrix, then each network, busiest
 * first. Only the picked one says its name; a dot on the others says something waits there, so a
 * quiet network needs no visit. More networks than fit scroll under a fading edge.
 */
@Composable
internal fun NetworkBar(
    sources: List<SourceCount>,
    selected: RoomSource,
    onSelect: (RoomSource) -> Unit,
    modifier: Modifier = Modifier
) {
    val scroll = rememberScrollState()
    GlassSurface(
        state = LocalPageGlass.current,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.raised,
        shadowElevation = Elevation.Floating,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .height(HomeBarHeight)
                .selectableGroup()
                .edgeFade(scroll)
                .horizontalScroll(scroll)
                .padding(horizontal = 8.dp)
        ) {
            sources.forEach { count ->
                key(count.source.toString()) {
                    NetworkItem(count, count.source == selected) { onSelect(count.source) }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NetworkItem(count: SourceCount, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val ground by animateColorAsState(
        colors.secondaryContainer.copy(alpha = if (isSelected) 1f else 0f),
        motion.defaultEffectsSpec()
    )
    val ink by animateColorAsState(
        if (isSelected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        motion.defaultEffectsSpec()
    )
    val label = stringResource(barLabel(count.source))
    val unread = count.unread.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    val description = if (unread > 0) {
        label + ", " + pluralStringResource(R.plurals.roomlist_unread, unread, unread)
    } else {
        label
    }
    // Its name unfolds as it is picked: the bar follows, so the whole of it ends up in view.
    val requester = remember { BringIntoViewRequester() }
    var width by remember { mutableIntStateOf(0) }
    val margin = with(LocalDensity.current) { ItemHeight.toPx() }
    LaunchedEffect(isSelected, width) {
        // With a little of its neighbours, so it never stops under the bar's fading edge.
        if (isSelected) requester.bringIntoView(Rect(-margin, 0f, width + margin, margin))
    }
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .bringIntoViewRequester(requester)
            .onSizeChanged { width = it.width }
            .height(ItemHeight)
            .clip(CircleShape)
            .background(ground)
            .hapticSelectable(isSelected, Role.Tab, onClick)
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(horizontal = 12.dp)
    ) {
        Box {
            CompositionLocalProvider(LocalContentColor provides ink) { SourceIcon(count.source) }
            UnreadMark(unread > 0 && !isSelected, Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp))
        }
        AnimatedVisibility(
            visible = isSelected,
            enter = expandHorizontally(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
            exit = shrinkHorizontally(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = ink,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(start = 8.dp, end = 4.dp)
            )
        }
    }
}

@Composable
private fun UnreadMark(visible: Boolean, modifier: Modifier) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
        modifier = modifier
    ) {
        Box(Modifier.size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
    }
}

@StringRes
private fun barLabel(source: RoomSource): Int =
    if (source == RoomSource.All) R.string.roomlist_filter_all else source.label

private val ItemHeight = 48.dp
