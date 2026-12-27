package org.phalanx.android.ui.screens.roomlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import org.phalanx.android.R
import org.phalanx.android.data.model.ConnectionState
import org.phalanx.android.ui.screens.room.ConnectionViewModel
import org.phalanx.android.ui.theme.Symbols

/**
 * "Connecting…" or "Offline", only while it lasts: a start-up that connects within a moment
 * shows nothing. Offline is a button, as in a room.
 */
@Composable
internal fun ConnectionLine(viewModel: ConnectionViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var settled by remember { mutableStateOf(ConnectionState.Online) }
    LaunchedEffect(state) {
        if (state == ConnectionState.Connecting) delay(CONNECTING_GRACE_MILLIS)
        settled = state
    }
    val offline = settled == ConnectionState.Offline
    val colors = MaterialTheme.colorScheme
    val ink = if (offline) colors.error else colors.onSurfaceVariant
    StatusLine(
        visible = settled != ConnectionState.Online,
        text = stringResource(if (offline) R.string.roomlist_offline else R.string.roomlist_connecting),
        color = ink,
        modifier = Modifier
            .clickable(enabled = offline, onClick = viewModel::reconnect)
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        if (offline) {
            Icon(Symbols.CloudOff, contentDescription = null, tint = ink, modifier = Modifier.size(18.dp))
        } else {
            LoadingIndicator(Modifier.size(18.dp), color = ink)
        }
    }
}

// Most starts connect within this; a shorter wait would flash the line on every launch.
private const val CONNECTING_GRACE_MILLIS = 1_500L
