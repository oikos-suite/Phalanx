package org.phalanx.android.ui.screens.media

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.components.OpenFileEffect
import org.phalanx.android.ui.components.TopNoticeHost
import org.phalanx.android.ui.screens.room.ProtectedRoomScreen

/** Swipes through the room's photos and videos, oldest to the left, starting on the one tapped. */
@Composable
fun MediaViewerScreen(
    onClose: () -> Unit,
    onJumpTo: (roomId: String, eventId: String) -> Unit,
    viewModel: MediaViewerViewModel = hiltViewModel()
) {
    ProtectedRoomScreen()
    val items by viewModel.items.collectAsStateWithLifecycle()
    val videos by viewModel.videos.collectAsStateWithLifecycle()
    val notice by viewModel.notice.collectAsStateWithLifecycle()
    val share by viewModel.shareRequest.collectAsStateWithLifecycle()
    ShareEffect(share, viewModel::onShared)
    val open by viewModel.openRequest.collectAsStateWithLifecycle()
    OpenFileEffect(open, viewModel::onOpened, chooser = true, onNoApp = viewModel::onNoApp)

    // Black in both themes, as a picture is best seen on. The pages draw it themselves, so swiping
    // them away can fade it.
    val ground = Color.Black
    Surface(
        color = Color.Transparent,
        contentColor = Color.White,
        modifier = Modifier.fillMaxSize()
    ) {
        val list = items
        val state = Modifier.fillMaxSize().background(ground)
        when {
            list == null -> Box(state, Alignment.Center) { LoadingIndicator(Modifier.size(64.dp)) }
            list.isEmpty() -> Box(state, Alignment.Center) {
                Text(stringResource(R.string.timeline_open_failed))
            }
            else -> Pager(list, videos, ground, viewModel, onClose, onJumpTo)
        }
        TopNoticeHost(notice, onDismiss = viewModel::dismissNotice)
    }
}

@Composable
private fun Pager(
    items: List<TimelineEntry.Message>,
    videos: Map<String, VideoFile>,
    ground: Color,
    viewModel: MediaViewerViewModel,
    onClose: () -> Unit,
    onJumpTo: (roomId: String, eventId: String) -> Unit
) {
    // Follows the item, not the index: older pages loading in shift every index along.
    var currentId by rememberSaveable { mutableStateOf(viewModel.entryId) }
    val pager = rememberPagerState(initialPage = items.indexOfFirst { it.id == currentId }.coerceAtLeast(0)) {
        items.size
    }
    LaunchedEffect(items) {
        val index = items.indexOfFirst { it.id == currentId }
        if (index >= 0 && index != pager.currentPage) pager.scrollToPage(index)
    }
    LaunchedEffect(pager, items) {
        snapshotFlow { pager.settledPage }.collect { page ->
            val entry = items.getOrNull(page) ?: return@collect
            currentId = entry.id
            viewModel.loadVideo(entry)
            if (page == 0) viewModel.loadOlder()
        }
    }
    var zoomed by remember { mutableStateOf(false) }
    var chrome by rememberSaveable { mutableStateOf(true) }
    SwipeToDismiss(enabled = !zoomed, background = ground, onDismiss = onClose) {
        HorizontalPager(
            state = pager,
            key = { items[it].id },
            userScrollEnabled = !zoomed,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val entry = items[page]
            MediaPage(
                entry = entry,
                video = videos[entry.id],
                active = page == pager.settledPage,
                onTap = { chrome = !chrome },
                onZoomed = { if (page == pager.settledPage) zoomed = it }
            )
        }
    }
    Box(Modifier.fillMaxSize()) {
        val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        AnimatedVisibility(visible = chrome, enter = fadeIn(fade), exit = fadeOut(fade)) {
            items.getOrNull(pager.settledPage)?.let { entry ->
                val eventId = entry.eventId
                ViewerChrome(
                    entry = entry,
                    viewModel = viewModel,
                    onClose = onClose,
                    onJumpTo = eventId?.let { { onJumpTo(viewModel.roomId, it) } }
                )
            }
        }
    }
}
