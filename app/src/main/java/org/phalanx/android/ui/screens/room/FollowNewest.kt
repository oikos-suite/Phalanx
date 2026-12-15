package org.phalanx.android.ui.screens.room

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.filter
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.components.LocalUiSounds
import org.phalanx.android.ui.components.UiSound

/**
 * A message arriving while the user reads the newest ones should come into view, not land below
 * the fold because the list kept its anchor on the previous item. Whether the user is [following]
 * the newest messages is only decided when a scroll ends, so a burst of arrivals can't push the
 * list out of following by itself. A message this account sends always shows, and someone else's
 * plays the arrival sound when sounds are on.
 */
@Composable
internal fun FollowNewest(
    listState: LazyListState,
    entries: List<TimelineEntry>,
    following: MutableState<Boolean>,
    reducedMotion: Boolean
) {
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .filter { scrolling -> !scrolling }
            .collect { following.value = listState.firstVisibleItemIndex <= 1 }
    }
    val sounds = LocalUiSounds.current
    val newest = entries.firstOrNull()
    // Only a message that arrived since the list was last shown counts: coming back to the
    // conversation must neither drop the reader at the bottom nor chime.
    var shownNewest by rememberSaveable { mutableStateOf(newest?.id) }
    LaunchedEffect(newest?.id) {
        val previous = shownNewest
        if (newest?.id == previous) return@LaunchedEffect
        shownNewest = newest?.id
        val own = (newest as? TimelineEntry.Message)?.isOwn
        // A message that landed on top of the last one, not one left on top by a removal.
        if (own == false && entries.any { it.id == previous }) sounds.play(UiSound.Received)
        if (following.value || own == true) {
            if (reducedMotion) listState.scrollToItem(0) else listState.animateScrollToItem(0)
        }
    }
}
