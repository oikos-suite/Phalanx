package org.phalanx.android.ui.screens.search

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.phalanx.android.ui.components.hapticSelectable
import org.phalanx.android.ui.theme.ChipShape

/**
 * What to look for, as words on the overlay with one tinted chip behind the chosen one: choosing
 * another slides and stretches it across, the way the network tabs move their pill.
 */
@Composable
internal fun SearchCategoryRow(selected: SearchCategory, onSelect: (SearchCategory) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val index = SearchCategory.entries.indexOf(selected)
    // Where the chosen chip sits, read from the row's layout so scrolling keeps up.
    val placed by remember(index) {
        derivedStateOf {
            val info = listState.layoutInfo
            info.visibleItemsInfo.firstOrNull { it.index == index }
                ?.let { (it.offset - info.viewportStartOffset).toFloat() to it.size.toFloat() }
        }
    }
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val x by animateFloatAsState(placed?.first ?: 0f, spatial)
    val width by animateFloatAsState(placed?.second ?: 0f, spatial)
    val pill = colors.primaryContainer
    val corner = with(LocalDensity.current) { ChipCorner.toPx() }
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = Modifier
            .padding(top = 4.dp, bottom = 10.dp)
            .height(ChipHeight)
            .drawBehind {
                if (placed == null || width <= 0f) return@drawBehind
                drawRoundRect(
                    color = pill,
                    topLeft = Offset(x, 0f),
                    size = Size(width, size.height),
                    cornerRadius = CornerRadius(corner)
                )
            }
            .selectableGroup()
    ) {
        items(SearchCategory.entries, key = { it.name }) { entry ->
            val checked = entry == selected
            val content by animateColorAsState(
                if (checked) colors.onPrimaryContainer else colors.onSurface,
                MaterialTheme.motionScheme.defaultEffectsSpec()
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(ChipHeight)
                    .clip(ChipShape)
                    .hapticSelectable(selected = checked, role = Role.RadioButton, onClick = { onSelect(entry) })
                    .padding(horizontal = 14.dp)
            ) {
                Text(
                    stringResource(entry.label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = content
                )
            }
        }
    }
}

private val ChipHeight = 36.dp
private val ChipCorner = 10.dp
