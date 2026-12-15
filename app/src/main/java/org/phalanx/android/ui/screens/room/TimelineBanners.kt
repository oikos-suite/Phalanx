package org.phalanx.android.ui.screens.room

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.HazeState
import org.phalanx.android.R
import org.phalanx.android.data.model.Bridge

/**
 * What floats at the top of the timeline, [top] below the bar: the offline and bridge login
 * banners, the summary card, and the pill back to the first unread message, frosted over the
 * timeline's own [glass].
 */
@Composable
internal fun BoxScope.TimelineBanners(
    top: Dp,
    bridge: Bridge?,
    onOpenRoom: (String) -> Unit,
    summary: SummaryViewModel,
    /** Summaries are on, so the pill offers to sum the unread messages up. */
    canSummarize: Boolean,
    viewModel: RoomViewModel,
    unread: UnreadViewModel,
    glass: HazeState?
) {
    val offer by unread.offer.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.align(Alignment.TopCenter).padding(top = top + 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OfflineBanner()
        BridgeLoginBanner(bridge, onOpenBotChat = onOpenRoom)
        SummaryCard(summary, viewModel)
        UnreadJump(
            offer,
            onJump = {
                unread.jump(viewModel::jumpTo) { viewModel.notify(R.string.timeline_focus_not_found) }
            },
            onDismiss = unread::dismiss,
            glass = glass,
            onSummarize = if (canSummarize) summary::start else null
        )
    }
}
