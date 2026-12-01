package org.phalanx.android.ui.screens.roomlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.phalanx.android.R
import org.phalanx.android.data.model.ConnectionState
import org.phalanx.android.ui.screens.room.ConnectionViewModel
import org.phalanx.android.ui.theme.Symbols

/**
 * The greeting, then the network tabs. Once the list scrolls under them the whole block turns one
 * tone deeper, the M3 way of marking the edge, instead of a line drawn under the tabs. Under the
 * title, a word on the connection whenever the list may be behind.
 */
@Composable
internal fun RoomListTopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    navigationIcon: @Composable () -> Unit,
    actions: @Composable () -> Unit,
    tabs: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val scrolled = scrollBehavior.state.overlappedFraction > 0f
    val container by animateColorAsState(
        if (scrolled) colors.surfaceContainer else colors.surface,
        MaterialTheme.motionScheme.defaultEffectsSpec()
    )
    Column(Modifier.background(container)) {
        // One row: the title and the account button share it, so there is no empty band above
        // the title as with a large app bar.
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = stringResource(rememberGreeting()),
                        style = MaterialTheme.typography.headlineLarge,
                        fontSize = GreetingSize,
                        lineHeight = GreetingLine,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    ConnectionLine()
                }
            },
            navigationIcon = navigationIcon,
            actions = { actions() },
            expandedHeight = 84.dp,
            // The column behind draws the colour, so the title row and the tabs change as one.
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent
            ),
            scrollBehavior = scrollBehavior
        )
        tabs()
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
            horizontalArrangement = Arrangement.spacedBy(6.dp),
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

// The greeting is the screen's headline, as in Wanda: larger than an app bar title, one line.
private val GreetingSize = 36.sp
private val GreetingLine = 44.sp
