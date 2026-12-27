package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.phalanx.android.R
import org.phalanx.android.ui.components.withHaptic
import org.phalanx.android.ui.theme.Symbols
import org.phalanx.android.ui.theme.TileShape
import org.phalanx.android.ui.theme.page

/**
 * What the thumb reaches on the home screen: the networks, then the search, floating over the foot
 * of the list, which fades into the page behind them. With no bridged network there is nothing to
 * choose from, so the search stands alone and says its name. [onSearchPlaced] tells where its
 * centre is, for the search to open from there.
 */
@Composable
internal fun HomeBar(
    sources: List<SourceCount>,
    selected: RoomSource,
    onSource: (RoomSource) -> Unit,
    onSearch: () -> Unit,
    onSearchPlaced: (Offset) -> Unit = {}
) {
    val page = MaterialTheme.colorScheme.page
    val fade = remember(page) {
        Brush.verticalGradient(0f to page.copy(alpha = 0f), FADE_FULL to page.copy(alpha = FADE_FOOT))
    }
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxWidth()
            .background(fade)
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 12.dp)
    ) {
        val search = Modifier.onGloballyPositioned { onSearchPlaced(it.boundsInRoot().center) }
        if (sources.size > UNBRIDGED) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NetworkBar(sources, selected, onSource, Modifier.weight(1f, fill = false))
                SearchButton(onSearch, search)
            }
        } else {
            WideSearchButton(onSearch, search)
        }
    }
}

@Composable
private fun SearchButton(onSearch: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    FloatingActionButton(
        onClick = withHaptic(HapticFeedbackType.ContextClick, onSearch),
        shape = TileShape,
        containerColor = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = modifier.size(HomeBarHeight)
    ) {
        Icon(Symbols.Search, contentDescription = stringResource(R.string.search_open))
    }
}

@Composable
private fun WideSearchButton(onSearch: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    ExtendedFloatingActionButton(
        text = { Text(stringResource(R.string.search_open), style = MaterialTheme.typography.titleMedium) },
        icon = { Icon(Symbols.Search, contentDescription = null) },
        onClick = withHaptic(HapticFeedbackType.ContextClick, onSearch),
        shape = TileShape,
        containerColor = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
        modifier = modifier.height(HomeBarHeight)
    )
}

/** The networks and the search share one height, so they read as one bar in two parts. */
internal val HomeBarHeight = 64.dp

/** All and Matrix: the two sources that are there without any bridge, and hold the same chats. */
private const val UNBRIDGED = 2

// The list is still readable at the bar's top edge and gone behind its lower half.
private const val FADE_FULL = 0.7f
private const val FADE_FOOT = 0.96f
