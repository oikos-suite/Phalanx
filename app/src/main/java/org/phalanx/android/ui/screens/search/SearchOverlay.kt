package org.phalanx.android.ui.screens.search

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.phalanx.android.R
import org.phalanx.android.ui.components.OpenFileEffect
import org.phalanx.android.ui.components.SearchField
import org.phalanx.android.ui.components.TopNoticeHost
import org.phalanx.android.ui.components.backPreview
import org.phalanx.android.ui.components.rememberBackPreview
import org.phalanx.android.ui.theme.page

/**
 * Searches chats by name and messages, photos, videos and files through the on-device index.
 * Shown over the chat list; back or the arrow closes it.
 */
@Composable
fun SearchOverlay(
    onClose: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onOpenMessage: (roomId: String, eventId: String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val category by viewModel.category.collectAsStateWithLifecycle()
    val results by viewModel.results.collectAsStateWithLifecycle()
    val notice by viewModel.notice.collectAsStateWithLifecycle()
    val openRequest by viewModel.openRequest.collectAsStateWithLifecycle()
    val close = {
        viewModel.reset()
        onClose()
    }
    val back = rememberBackPreview(enabled = true, onBack = close)
    OpenFileEffect(openRequest, viewModel::onOpened, onNoApp = viewModel::onNoApp)

    Surface(
        color = MaterialTheme.colorScheme.page,
        modifier = Modifier.fillMaxSize().backPreview(back)
    ) {
        Column(Modifier.statusBarsPadding()) {
            SearchField(
                query,
                viewModel::onQueryChange,
                R.string.search_hint,
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                onBack = close
            )
            SearchCategoryRow(category, viewModel::onCategory)
            // A new kind of result fades through rather than swapping in place.
            val motion = MaterialTheme.motionScheme
            AnimatedContent(
                targetState = category,
                transitionSpec = {
                    val enter = fadeIn(motion.defaultEffectsSpec()) +
                        scaleIn(motion.defaultSpatialSpec(), initialScale = SWAP_FROM_SCALE)
                    enter togetherWith fadeOut(motion.fastEffectsSpec())
                }
            ) { shown ->
                SearchResultsList(
                    query = query,
                    category = shown,
                    results = results,
                    onOpenRoom = { roomId ->
                        close()
                        onOpenRoom(roomId)
                    },
                    onOpenMessage = { roomId, eventId ->
                        close()
                        onOpenMessage(roomId, eventId)
                    },
                    onOpenFile = viewModel::openFile,
                    onShowCategory = viewModel::onCategory,
                    onLoadMore = viewModel::loadMore
                )
            }
        }
        TopNoticeHost(notice, onDismiss = viewModel::dismissNotice)
    }
}

private const val SWAP_FROM_SCALE = 0.96f
