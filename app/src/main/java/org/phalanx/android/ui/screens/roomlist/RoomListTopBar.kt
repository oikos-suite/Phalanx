package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.phalanx.android.R
import org.phalanx.android.data.model.ConnectionState
import org.phalanx.android.ui.components.BarEdge
import org.phalanx.android.ui.components.LocalPageGlass
import org.phalanx.android.ui.components.barGround
import org.phalanx.android.ui.screens.room.ConnectionViewModel
import org.phalanx.android.ui.theme.Symbols

/**
 * The large title over the screen's glow, then the network tabs. The title folds into the bar as
 * the list scrolls, and once the list runs under them the whole block takes a ground, the M3 way of
 * marking the edge. Under the title, [status]: a word on the connection whenever the list may be
 * behind, and on ghost mode.
 */
@Composable
internal fun RoomListTopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable () -> Unit,
    tabs: @Composable () -> Unit,
    status: @Composable () -> Unit = {
        ConnectionLine()
        GhostLine()
    }
) {
    // Clear at rest, so the glow behind the title shows through; glass once chats run under it.
    val scrolled by remember(scrollBehavior) { derivedStateOf { scrollBehavior.state.overlappedFraction > 0f } }
    val glass = LocalPageGlass.current
    Column(Modifier.barGround(glass, scrolled)) {
        LargeFlexibleTopAppBar(
            title = {
                Column {
                    Text(text = stringResource(R.string.roomlist_title), fontWeight = FontWeight.ExtraBold)
                    status()
                }
            },
            navigationIcon = navigationIcon,
            actions = { actions() },
            // The column behind draws the colour, so the title row and the tabs change as one.
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent
            ),
            scrollBehavior = scrollBehavior
        )
        tabs()
        BarEdge(glass != null, scrolled)
    }
}

/**
 * "Connecting…" or "Offline", only while it lasts: a start-up that connects within a moment
 * shows nothing. Offline is a button, as in a room.
 */
@Composable
private fun ConnectionLine(viewModel: ConnectionViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var settled by remember { mutableStateOf(ConnectionState.Online) }
    LaunchedEffect(state) {
        if (state == ConnectionState.Connecting) delay(CONNECTING_GRACE_MILLIS)
        settled = state
    }
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = settled != ConnectionState.Online,
        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
    ) {
        val offline = settled == ConnectionState.Offline
        val color = if (offline) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable(enabled = offline, onClick = viewModel::reconnect)
                .semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            if (offline) {
                Icon(Symbols.CloudOff, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            } else {
                LoadingIndicator(Modifier.size(16.dp), color = color)
            }
            Text(
                text = stringResource(if (offline) R.string.roomlist_offline else R.string.roomlist_connecting),
                style = MaterialTheme.typography.labelMedium,
                color = color
            )
        }
    }
}

// Most starts connect within this; a shorter wait would flash the line on every launch.
private const val CONNECTING_GRACE_MILLIS = 1_500L
